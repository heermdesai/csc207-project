package use_case.group_data;

import entity.Expense;
import entity.Group;
import entity.Settlement;

import java.util.List;

/**
 * Shared read operations for use cases that need a group's expenses and payments.
 */
public interface GroupFinancialDataAccessInterface {

    /**
     * Returns the group for the given group id.
     * @param groupId the group id
     * @return the group
     */
    Group getGroup(String groupId);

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

    /**
     * Returns the current email.
     * @return the current email
     */
    String getCurrentEmail();
}
