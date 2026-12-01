package use_case.edit_expense;

import entity.Expense;
import entity.Group;

/**
 * What Edit Expense needs from storage.
 */
public interface EditExpenseDataAccessInterface {
    /** Returns the group with this id, or null if it doesn't exist. */
    Group getGroup(String groupId);

    /** Returns the expense with this id, or null if it doesn't exist. */
    Expense getExpense(String expenseId);

    /** Swaps the stored expense that has the same id for this one. */
    void replaceExpense(Expense expense);
}
