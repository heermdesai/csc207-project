package data_access;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupabaseExpenseDataAccessObjectTest {
    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";
    private static final LocalDate DAY = LocalDate.of(2026, 11, 30);

    private FakeSupabaseServer supabase;
    private SupabaseExpenseDataAccessObject dao;
    private String loggedIn = ALICE;

    @BeforeEach
    void setUp() throws IOException {
        this.supabase = new FakeSupabaseServer();
        this.supabase.start();
        final SupabaseGroupDataAccessObject groups = new SupabaseGroupDataAccessObject(this.supabase.client());
        final Group roommates = new Group("g1", "Roommates", "ABC234", "CAD", ALICE);
        roommates.addMember(BOB);
        groups.save(roommates);
        this.dao = new SupabaseExpenseDataAccessObject(this.supabase.client(), groups, () -> this.loggedIn);
    }

    @AfterEach
    void tearDown() {
        this.supabase.stop();
    }

    private static Expense expense(String id, String description, String amount) {
        return new Expense(id, "g1", description, ALICE, List.of(ALICE, BOB), new BigDecimal(amount),
                "CAD", DAY, new EqualSplitStrategy());
    }

    @Test
    void groupComesFromTheGroupStorage() {
        assertEquals("Roommates", this.dao.getGroup("g1").getName());
    }

    @Test
    void savedExpenseComesBackExactlyTheSame() {
        this.dao.saveExpense(expense("e1", "Groceries", "10.10"));

        final Expense saved = this.dao.getExpenses("g1").get(0);
        assertEquals("Groceries", saved.getDescription());
        assertEquals(ALICE, saved.getPayerEmail());
        assertEquals(List.of(ALICE, BOB), saved.getParticipantEmails());
        assertEquals(new BigDecimal("10.10"), saved.getAmount());
        assertEquals(DAY, saved.getDate());
        assertEquals(new BigDecimal("5.05"), saved.getShares().get(BOB));
    }

    @Test
    void onlyThatGroupsExpensesAreReturnedInOrder() {
        this.dao.saveExpense(expense("e1", "Groceries", "10.00"));
        this.dao.saveExpense(expense("e2", "Pizza", "24.00"));
        this.dao.saveExpense(new Expense("e3", "other-group", "Taxi", BOB, List.of(BOB), new BigDecimal("8.00"),
                "CAD", DAY, new EqualSplitStrategy()));

        final List<Expense> expenses = this.dao.getExpenses("g1");
        assertEquals(2, expenses.size());
        assertEquals("Groceries", expenses.get(0).getDescription());
        assertEquals("Pizza", expenses.get(1).getDescription());
    }

    @Test
    void expenseCanBeFoundEditedAndDeleted() {
        this.dao.saveExpense(expense("e1", "Groceries", "10.00"));
        this.dao.saveExpense(expense("e2", "Pizza", "24.00"));

        this.dao.replaceExpense(expense("e1", "Groceries and snacks", "12.50"));
        assertEquals("Groceries and snacks", this.dao.getExpense("e1").getDescription());
        assertEquals("Groceries and snacks", this.dao.getExpenses("g1").get(0).getDescription());

        this.dao.deleteExpense("e1");
        assertNull(this.dao.getExpense("e1"));
        assertEquals(1, this.dao.getExpenses("g1").size());
    }

    @Test
    void settlementsAreSavedPerGroup() {
        this.dao.saveSettlement(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("5.00"), DAY));

        final List<Settlement> settlements = this.dao.getSettlements("g1");
        assertEquals(1, settlements.size());
        assertEquals(BOB, settlements.get(0).getFromEmail());
        assertEquals(new BigDecimal("5.00"), settlements.get(0).getAmount());
        assertTrue(this.dao.getSettlements("other-group").isEmpty());
    }

    @Test
    void currentEmailComesFromWhoeverIsLoggedIn() {
        assertEquals(ALICE, this.dao.getCurrentEmail());
        this.loggedIn = BOB;
        assertEquals(BOB, this.dao.getCurrentEmail());
    }

    @Test
    void deletingOneGroupsExpensesKeepsOtherGroups() {
        this.dao.saveExpense(expense("e1", "Groceries", "10.00"));
        this.dao.saveSettlement(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("5.00"), DAY));
        this.dao.saveExpense(new Expense("e2", "other-group", "Taxi", BOB, List.of(BOB), new BigDecimal("8.00"),
                "CAD", DAY, new EqualSplitStrategy()));

        this.dao.deleteAllForGroup("g1");

        assertTrue(this.dao.getExpenses("g1").isEmpty());
        assertTrue(this.dao.getSettlements("g1").isEmpty());
        assertEquals(1, this.dao.getExpenses("other-group").size());
    }

    @Test
    void foreignCurrencyDetailsComeBackToo() {
        this.dao.saveExpense(new Expense("e1", "g1", "Dinner", ALICE, List.of(ALICE, BOB), new BigDecimal("75.00"),
                "CAD", DAY, new EqualSplitStrategy(), new BigDecimal("50.00"), "EUR", new BigDecimal("1.5")));

        final Expense saved = this.dao.getExpenses("g1").get(0);
        assertEquals(new BigDecimal("75.00"), saved.getAmount());
        assertEquals(new BigDecimal("50.00"), saved.getOriginalAmount());
        assertEquals("EUR", saved.getOriginalCurrency());
        assertEquals(new BigDecimal("1.5"), saved.getExchangeRate());
    }
}
