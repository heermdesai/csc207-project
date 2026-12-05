package use_case.view_dashboard;

import java.util.ArrayList;
import java.util.List;

/**
 * The result of the View Dashboard use case: the user's balance per group and their recent expenses.
 */
public class ViewDashboardOutputData {
    private final List<GroupBalanceData> balances;
    private final List<RecentExpenseData> recentExpenses;

    /**
     * Creates a new view dashboard output data.
     * @param balances the balances
     * @param recentExpenses the recent expenses
     */
    public ViewDashboardOutputData(List<GroupBalanceData> balances, List<RecentExpenseData> recentExpenses) {
        this.balances = new ArrayList<>(balances);
        this.recentExpenses = new ArrayList<>(recentExpenses);
    }

    /**
     * Returns the balances.
     * @return the balances
     */
    public List<GroupBalanceData> getBalances() {
        return new ArrayList<>(this.balances);
    }

    /**
     * Returns the recent expenses.
     * @return the recent expenses
     */
    public List<RecentExpenseData> getRecentExpenses() {
        return new ArrayList<>(this.recentExpenses);
    }
}
