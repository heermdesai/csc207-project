package use_case.view_dashboard;

import entity.Expense;
import entity.Settlement;

import java.util.List;

/**
 * What the View Dashboard use case needs from expense storage: a group's expenses and settlements.
 */
public interface ViewDashboardExpenseDataAccessInterface {
    /**
     * Returns the expenses for the given group id.
     * @param groupId the group id
     * @return the expenses
     */
    List<Expense> getExpenses(String groupId);

    /**
     * Returns the settlements for the given group id.
     * @param groupId the group id
     * @return the settlements
     */
    List<Settlement> getSettlements(String groupId);
}
