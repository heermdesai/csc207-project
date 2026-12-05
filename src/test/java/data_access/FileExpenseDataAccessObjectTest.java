package data_access;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileExpenseDataAccessObjectTest {

    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";

    @TempDir
    Path folder;

    private FileGroupDataAccessObject groups;
    private String expensesFile;

    @BeforeEach
    void setUp() {
        this.groups = new FileGroupDataAccessObject(this.folder.resolve("groups.json").toString());
        final Group trip = new Group("g1", "Trip", "ABC123", "CAD", ALICE);
        trip.addMember(BOB);
        this.groups.save(trip);
        this.expensesFile = this.folder.resolve("expenses.json").toString();
    }

    private static Expense dinner(String id, String groupId) {
        return new Expense(id, groupId, "Dinner", ALICE, List.of(ALICE, BOB), new BigDecimal("60.00"), "CAD",
                LocalDate.of(2026, 11, 30), new EqualSplitStrategy());
    }

    @Test
    void expensesAreStillThereAfterReopening() {
        new FileExpenseDataAccessObject(this.expensesFile, this.groups, () -> ALICE).saveExpense(dinner("e1", "g1"));

        final FileExpenseDataAccessObject reopened = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE);
        final List<Expense> expenses = reopened.getExpenses("g1");
        assertEquals(1, expenses.size());
        assertEquals("Dinner", expenses.get(0).getDescription());
        assertEquals(new BigDecimal("60.00"), expenses.get(0).getAmount());
        assertEquals(List.of(ALICE, BOB), expenses.get(0).getParticipantEmails());
    }

    @Test
    void onlyThatGroupsExpensesAreReturned() {
        final FileExpenseDataAccessObject storage = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE);
        storage.saveExpense(dinner("e1", "g1"));
        storage.saveExpense(dinner("e2", "g2"));

        assertEquals(1, storage.getExpenses("g1").size());
        assertTrue(storage.getExpenses("missing").isEmpty());
    }

    @Test
    void settlementsAreSavedPerGroup() {
        new FileExpenseDataAccessObject(this.expensesFile, this.groups, () -> ALICE).saveSettlement(
                new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("30.00"), LocalDate.of(2026, 12, 1)));

        final FileExpenseDataAccessObject reopened = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE);
        assertEquals(1, reopened.getSettlements("g1").size());
        assertTrue(reopened.getSettlements("g2").isEmpty());
    }

    @Test
    void groupsComeFromGroupStorageAndEmailFromWhoeverIsLoggedIn() {
        final String[] loggedIn = {ALICE};
        final FileExpenseDataAccessObject storage = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> loggedIn[0]);

        assertSame(this.groups.getGroup("g1"), storage.getGroup("g1"));
        assertEquals(ALICE, storage.getCurrentEmail());
        loggedIn[0] = BOB;
        assertEquals(BOB, storage.getCurrentEmail());
    }

    @Test
    void deletingOneGroupsExpensesKeepsOtherGroupsAfterReopening() {
        final FileExpenseDataAccessObject dao = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE);
        dao.saveExpense(dinner("e1", "g1"));
        dao.saveExpense(dinner("e2", "g2"));
        dao.saveSettlement(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("30.00"), LocalDate.of(2026, 11, 30)));

        dao.deleteAllForGroup("g1");
        final FileExpenseDataAccessObject reopened = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE);

        assertTrue(reopened.getExpenses("g1").isEmpty());
        assertTrue(reopened.getSettlements("g1").isEmpty());
        assertEquals(1, reopened.getExpenses("g2").size());
    }

    @Test
    void foreignCurrencyDetailsAreSavedToo() {
        final Expense paris = new Expense("e1", "g1", "Dinner", ALICE, List.of(ALICE, BOB), new BigDecimal("75.00"),
                "CAD", LocalDate.of(2026, 11, 30), new EqualSplitStrategy(),
                new BigDecimal("50.00"), "EUR", new BigDecimal("1.5"));
        new FileExpenseDataAccessObject(this.expensesFile, this.groups, () -> ALICE).saveExpense(paris);

        final Expense loaded = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE).getExpenses("g1").get(0);
        assertEquals(new BigDecimal("75.00"), loaded.getAmount());
        assertEquals(new BigDecimal("50.00"), loaded.getOriginalAmount());
        assertEquals("EUR", loaded.getOriginalCurrency());
        assertEquals(new BigDecimal("1.5"), loaded.getExchangeRate());
    }

    @Test
    void oldExpensesWithoutCurrencyDetailsStillLoad() throws java.io.IOException {
        // An expense saved before foreign currencies existed
        java.nio.file.Files.writeString(Path.of(this.expensesFile), "{\"expenses\":[{\"id\":\"e1\",\"groupId\":\"g1\","
                + "\"description\":\"Dinner\",\"payer\":\"" + ALICE + "\",\"participants\":[\"" + ALICE + "\"],"
                + "\"amount\":\"60.00\",\"currency\":\"CAD\",\"date\":\"2026-11-30\"}],\"settlements\":[]}");

        final Expense loaded = new FileExpenseDataAccessObject(this.expensesFile, this.groups,
                () -> ALICE).getExpenses("g1").get(0);
        assertEquals(new BigDecimal("60.00"), loaded.getOriginalAmount());
        assertEquals("CAD", loaded.getOriginalCurrency());
        assertEquals(BigDecimal.ONE, loaded.getExchangeRate());
    }
}
