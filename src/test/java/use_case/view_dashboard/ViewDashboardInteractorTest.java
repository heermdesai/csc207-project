package use_case.view_dashboard;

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

class ViewDashboardInteractorTest {

    private static final String SAKY = "saky@mail.com";
    private static final String HEER = "heer@mail.com";

    private final List<Group> groups = new ArrayList<>();
    private final Map<String, List<Expense>> expenses = new HashMap<>();
    private final Map<String, List<Settlement>> settlements = new HashMap<>();
    private ViewDashboardOutputData result;
    private String error;
    private ViewDashboardInteractor interactor;

    @BeforeEach
    void setUp() {
        final ViewDashboardGroupDataAccessInterface groupStorage = email -> {
            final List<Group> mine = new ArrayList<>();
            for (Group group : this.groups) {
                if (group.isMember(email)) {
                    mine.add(group);
                }
            }
            return mine;
        };
        final ViewDashboardExpenseDataAccessInterface expenseStorage = new ViewDashboardExpenseDataAccessInterface() {
            @Override
            public List<Expense> getExpenses(String groupId) {
                return ViewDashboardInteractorTest.this.expenses.getOrDefault(groupId, List.of());
            }

            @Override
            public List<Settlement> getSettlements(String groupId) {
                return ViewDashboardInteractorTest.this.settlements.getOrDefault(groupId, List.of());
            }
        };
        final ViewDashboardOutputBoundary presenter = new ViewDashboardOutputBoundary() {
            @Override
            public void prepareSuccessView(ViewDashboardOutputData outputData) {
                ViewDashboardInteractorTest.this.result = outputData;
            }

            @Override
            public void prepareFailView(String errorMessage) {
                ViewDashboardInteractorTest.this.error = errorMessage;
            }
        };
        this.interactor = new ViewDashboardInteractor(groupStorage, expenseStorage,
                email -> nameFor(email), presenter);
    }

    private static String nameFor(String email) {
        String name = "Saky";
        if (email.equals(HEER)) {
            name = "Heer";
        }
        return name;
    }

    private Group group(String id, String name) {
        final Group group = new Group(id, name, "CODE" + id, "CAD", SAKY);
        group.addMember(HEER);
        this.groups.add(group);
        return group;
    }

    private void spend(String groupId, String description, String payer, String amount, LocalDate date) {
        this.expenses.computeIfAbsent(groupId, key -> new ArrayList<>()).add(new Expense(
                description + date, groupId, description, payer, List.of(SAKY, HEER), new BigDecimal(amount),
                "CAD", date, new EqualSplitStrategy()));
    }

    @Test
    void showsMyBalanceInEachGroup() {
        group("g1", "Roommates");
        group("g2", "Trip");
        spend("g1", "Groceries", HEER, "90.00", LocalDate.of(2026, 11, 30));
        spend("g2", "Gas", SAKY, "40.00", LocalDate.of(2026, 11, 29));

        this.interactor.execute(new ViewDashboardInputData(SAKY));

        assertNull(this.error);
        assertEquals(2, this.result.getBalances().size());
        assertEquals(0, new BigDecimal("-45.00").compareTo(this.result.getBalances().get(0).getBalance()));
        assertEquals(0, new BigDecimal("20.00").compareTo(this.result.getBalances().get(1).getBalance()));
    }

    @Test
    void settlementsCountTowardsTheBalance() {
        group("g1", "Roommates");
        spend("g1", "Groceries", HEER, "90.00", LocalDate.of(2026, 11, 30));
        this.settlements.put("g1", List.of(new Settlement("s1", "g1", SAKY, HEER, new BigDecimal("45.00"),
                LocalDate.of(2026, 12, 1))));

        this.interactor.execute(new ViewDashboardInputData(SAKY));

        assertEquals(0, BigDecimal.ZERO.compareTo(this.result.getBalances().get(0).getBalance()));
    }

    @Test
    void recentExpensesAreNewestFirstAndCappedAtFive() {
        group("g1", "Roommates");
        for (int day = 1; day <= 7; day++) {
            String payer = HEER;
            if (day % 2 == 0) {
                payer = SAKY;
            }
            spend("g1", "Item" + day, payer, "10.00", LocalDate.of(2026, 11, day));
        }

        this.interactor.execute(new ViewDashboardInputData(SAKY));

        final List<RecentExpenseData> recent = this.result.getRecentExpenses();
        assertEquals(ViewDashboardInteractor.RECENT_LIMIT, recent.size());
        assertEquals("Item7", recent.get(0).getDescription());
        assertEquals("Item3", recent.get(4).getDescription());
        assertEquals("Heer", recent.get(0).getPayerName());
        assertFalse(recent.get(0).isPaidByYou());
        assertTrue(recent.get(1).isPaidByYou());
    }

    @Test
    void groupsUserIsNotInAreLeftOut() {
        final Group other = new Group("g9", "Not mine", "CODEX", "USD", HEER);
        this.groups.add(other);

        this.interactor.execute(new ViewDashboardInputData(SAKY));

        assertTrue(this.result.getBalances().isEmpty());
        assertTrue(this.result.getRecentExpenses().isEmpty());
    }

    @Test
    void missingEmailFails() {
        this.interactor.execute(new ViewDashboardInputData(" "));
        assertEquals("You need to be logged in to see your dashboard.", this.error);
    }
}
