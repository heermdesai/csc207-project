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
        supabase = new FakeSupabaseServer();
        supabase.start();
        SupabaseGroupDataAccessObject groups = new SupabaseGroupDataAccessObject(supabase.client());
        Group roommates = new Group("g1", "Roommates", "ABC234", "CAD", ALICE);
        roommates.addMember(BOB);
        groups.save(roommates);
        dao = new SupabaseExpenseDataAccessObject(supabase.client(), groups, () -> loggedIn);
    }

    @AfterEach
    void tearDown() {
        supabase.stop();
    }

    private static Expense expense(String id, String description, String amount) {
        return new Expense(id, "g1", description, ALICE, List.of(ALICE, BOB), new BigDecimal(amount),
                "CAD", DAY, new EqualSplitStrategy());
    }

    @Test
    void groupComesFromTheGroupStorage() {
        assertEquals("Roommates", dao.getGroup("g1").getName());
    }

    @Test
    void savedExpenseComesBackExactlyTheSame() {
        dao.saveExpense(expense("e1", "Groceries", "10.10"));

        Expense saved = dao.getExpenses("g1").get(0);
        assertEquals("Groceries", saved.getDescription());
        assertEquals(ALICE, saved.getPayerEmail());
        assertEquals(List.of(ALICE, BOB), saved.getParticipantEmails());
        assertEquals(new BigDecimal("10.10"), saved.getAmount());
        assertEquals(DAY, saved.getDate());
        assertEquals(new BigDecimal("5.05"), saved.getShares().get(BOB));
    }

    @Test
    void onlyThatGroupsExpensesAreReturnedInOrder() {
        dao.saveExpense(expense("e1", "Groceries", "10.00"));
        dao.saveExpense(expense("e2", "Pizza", "24.00"));
        dao.saveExpense(new Expense("e3", "other-group", "Taxi", BOB, List.of(BOB), new BigDecimal("8.00"),
                "CAD", DAY, new EqualSplitStrategy()));

        List<Expense> expenses = dao.getExpenses("g1");
        assertEquals(2, expenses.size());
        assertEquals("Groceries", expenses.get(0).getDescription());
        assertEquals("Pizza", expenses.get(1).getDescription());
    }

    @Test
    void expenseCanBeFoundEditedAndDeleted() {
        dao.saveExpense(expense("e1", "Groceries", "10.00"));
        dao.saveExpense(expense("e2", "Pizza", "24.00"));

        dao.replaceExpense(expense("e1", "Groceries and snacks", "12.50"));
        assertEquals("Groceries and snacks", dao.getExpense("e1").getDescription());
        assertEquals("Groceries and snacks", dao.getExpenses("g1").get(0).getDescription());

        dao.deleteExpense("e1");
        assertNull(dao.getExpense("e1"));
        assertEquals(1, dao.getExpenses("g1").size());
    }

    @Test
    void settlementsAreSavedPerGroup() {
        dao.saveSettlement(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("5.00"), DAY));

        List<Settlement> settlements = dao.getSettlements("g1");
        assertEquals(1, settlements.size());
        assertEquals(BOB, settlements.get(0).getFromEmail());
        assertEquals(new BigDecimal("5.00"), settlements.get(0).getAmount());
        assertTrue(dao.getSettlements("other-group").isEmpty());
    }

    @Test
    void currentEmailComesFromWhoeverIsLoggedIn() {
        assertEquals(ALICE, dao.getCurrentEmail());
        loggedIn = BOB;
        assertEquals(BOB, dao.getCurrentEmail());
    }

    @Test
    void deletingAGroupsExpensesKeepsOtherGroups() {
        dao.saveExpense(expense("e1", "Groceries", "10.00"));
        dao.saveSettlement(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("5.00"), DAY));
        dao.saveExpense(new Expense("e2", "other-group", "Taxi", BOB, List.of(BOB), new BigDecimal("8.00"),
                "CAD", DAY, new EqualSplitStrategy()));

        dao.deleteAllForGroup("g1");

        assertTrue(dao.getExpenses("g1").isEmpty());
        assertTrue(dao.getSettlements("g1").isEmpty());
        assertEquals(1, dao.getExpenses("other-group").size());
    }

    @Test
    void foreignCurrencyDetailsComeBackToo() {
        dao.saveExpense(new Expense("e1", "g1", "Dinner", ALICE, List.of(ALICE, BOB), new BigDecimal("75.00"),
                "CAD", DAY, new EqualSplitStrategy(), new BigDecimal("50.00"), "EUR", new BigDecimal("1.5")));

        Expense saved = dao.getExpenses("g1").get(0);
        assertEquals(new BigDecimal("75.00"), saved.getAmount());
        assertEquals(new BigDecimal("50.00"), saved.getOriginalAmount());
        assertEquals("EUR", saved.getOriginalCurrency());
        assertEquals(new BigDecimal("1.5"), saved.getExchangeRate());
    }
}
