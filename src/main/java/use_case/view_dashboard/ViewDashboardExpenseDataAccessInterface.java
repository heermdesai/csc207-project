package use_case.view_dashboard;

import entity.Expense;
import entity.Settlement;

import java.util.List;

public interface ViewDashboardExpenseDataAccessInterface {
    List<Expense> getExpenses(String groupId);

    List<Settlement> getSettlements(String groupId);
}
