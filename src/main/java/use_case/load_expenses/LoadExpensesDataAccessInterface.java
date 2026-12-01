package use_case.load_expenses;

import entity.Expense;

import java.util.List;

/**
 * What Load Expenses needs from storage.
 */
public interface LoadExpensesDataAccessInterface {
    /** Returns every saved expense of this group, oldest first. */
    List<Expense> getExpenses(String groupId);
}
