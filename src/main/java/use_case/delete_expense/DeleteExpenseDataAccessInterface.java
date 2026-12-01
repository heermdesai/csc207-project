package use_case.delete_expense;

import entity.Expense;

/**
 * What Delete Expense needs from storage.
 */
public interface DeleteExpenseDataAccessInterface {
    /** Returns the expense with this id, or null if it doesn't exist. */
    Expense getExpense(String expenseId);

    void deleteExpense(String expenseId);
}
