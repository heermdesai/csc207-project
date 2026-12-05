package use_case.view_balances;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the View Balances use case with a pretend storage and presenter.
 */
class ViewBalancesInteractorTest {
    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";
    private static final String CHEN = "chen@mail.com";
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    private FakeStorage storage;
    private FakePresenter presenter;
    private ViewBalancesInteractor interactor;

    @BeforeEach
    void setUp() {
        final Group group = new Group("g1", "Trip", "K7X2QP", "CAD", ALICE);
        group.addMember(BOB);
        group.addMember(CHEN);
        this.storage = new FakeStorage(group);
        this.presenter = new FakePresenter();
        this.interactor = new ViewBalancesInteractor(this.storage, this.presenter);
    }

    private void addExpense(String id, String payer, String amount) {
        this.storage.expenses.add(new Expense(id, "g1", "Dinner", payer, List.of(ALICE, BOB, CHEN),
                new BigDecimal(amount), "CAD", DAY, new EqualSplitStrategy()));
    }

    private Map<String, BigDecimal> balancesByEmail() {
        final Map<String, BigDecimal> result = new HashMap<>();
        for (ViewBalancesOutputData.BalanceRow row : this.presenter.success.getBalances()) {
            result.put(row.getMemberEmail(), row.getAmount());
            assertEquals("CAD", row.getCurrencyCode());
        }
        return result;
    }

    @Test
    void expenseIsSplitIntoBalances() {
        addExpense("e1", ALICE, "90.00");

        this.interactor.execute(new ViewBalancesInputData("g1"));

        // Alice paid 90 and owes 30 of it: +60. Bob and Chen each owe 30.
        assertNull(this.presenter.error);
        final Map<String, BigDecimal> balances = balancesByEmail();
        assertEquals(0, new BigDecimal("60.00").compareTo(balances.get(ALICE)));
        assertEquals(0, new BigDecimal("-30.00").compareTo(balances.get(BOB)));
        assertEquals(0, new BigDecimal("-30.00").compareTo(balances.get(CHEN)));
        assertFalse(this.presenter.success.isAllSettledUp());
    }

    @Test
    void settlementReducesWhatIsOwed() {
        addExpense("e1", ALICE, "90.00");
        this.storage.settlements.add(new Settlement("s1", "g1", BOB, ALICE, new BigDecimal("30.00"), DAY));

        this.interactor.execute(new ViewBalancesInputData("g1"));

        final Map<String, BigDecimal> balances = balancesByEmail();
        assertEquals(0, BigDecimal.ZERO.compareTo(balances.get(BOB)));
        assertEquals(0, new BigDecimal("30.00").compareTo(balances.get(ALICE)));
    }

    @Test
    void noExpensesMeansEveryoneIsSettledUp() {
        this.interactor.execute(new ViewBalancesInputData("g1"));

        assertTrue(this.presenter.success.isAllSettledUp());
        assertEquals(3, this.presenter.success.getBalances().size());
    }

    @Test
    void missingGroupIdIsRejected() {
        this.interactor.execute(new ViewBalancesInputData("  "));
        assertEquals("Please select a group.", this.presenter.error);

        this.interactor.execute(new ViewBalancesInputData(null));
        assertEquals("Please select a group.", this.presenter.error);
    }

    @Test
    void unknownGroupIsRejected() {
        this.interactor.execute(new ViewBalancesInputData("nope"));
        assertEquals("Group not found.", this.presenter.error);
    }

    @Test
    void onlyMembersCanSeeBalances() {
        this.storage.currentEmail = "stranger@mail.com";
        this.interactor.execute(new ViewBalancesInputData("g1"));
        assertEquals("You must be a group member to view its balances.", this.presenter.error);

        this.storage.currentEmail = null;
        this.interactor.execute(new ViewBalancesInputData("g1"));
        assertEquals("You must be a group member to view its balances.", this.presenter.error);
    }

    /** Pretend storage holding one group, its expenses and settlements. */
    private static final class FakeStorage implements ViewBalancesDataAccessInterface {
        private final Group group;
        private final List<Expense> expenses = new ArrayList<>();
        private final List<Settlement> settlements = new ArrayList<>();
        private String currentEmail = ALICE;

        FakeStorage(Group group) {
            this.group = group;
        }

        @Override
        public Group getGroup(String groupId) {
            if (this.group.getId().equals(groupId)) {
                return this.group;
            }
            return null;
        }

        @Override
        public List<Expense> getExpenses(String groupId) {
            return new ArrayList<>(this.expenses);
        }

        @Override
        public List<Settlement> getSettlements(String groupId) {
            return new ArrayList<>(this.settlements);
        }

        @Override
        public String getCurrentEmail() {
            return this.currentEmail;
        }
    }

    /** Pretend presenter that remembers what it was given. */
    private static final class FakePresenter implements ViewBalancesOutputBoundary {
        private ViewBalancesOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(ViewBalancesOutputData outputData) {
            this.success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}
