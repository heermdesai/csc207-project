package use_case.group_data;

import entity.Expense;
import entity.Group;
import entity.Settlement;

import java.util.List;

/**
 * Shared read operations for use cases that need a group's expenses and payments.
 */
public interface GroupFinancialDataAccessInterface {

    Group getGroup(String groupId);

    List<Expense> getExpenses(String groupId);

    List<Settlement> getSettlements(String groupId);

    String getCurrentEmail();
}
