package use_case.view_dashboard;

import java.util.ArrayList;
import java.util.List;

public class ViewDashboardOutputData {
    private final List<GroupBalanceData> balances;
    private final List<RecentExpenseData> recentExpenses;

    public ViewDashboardOutputData(List<GroupBalanceData> balances, List<RecentExpenseData> recentExpenses) {
        this.balances = new ArrayList<>(balances);
        this.recentExpenses = new ArrayList<>(recentExpenses);
    }

    public List<GroupBalanceData> getBalances() {
        return new ArrayList<>(balances);
    }

    public List<RecentExpenseData> getRecentExpenses() {
        return new ArrayList<>(recentExpenses);
    }
}
