package interface_adapter.delete_expense;

import use_case.delete_expense.DeleteExpenseInputBoundary;
import use_case.delete_expense.DeleteExpenseInputData;

/**
 * Starts the Delete Expense use case for the selected expense.
 */
public class DeleteExpenseController {
    private final DeleteExpenseInputBoundary deleteExpenseInteractor;

    public DeleteExpenseController(DeleteExpenseInputBoundary deleteExpenseInteractor) {
        this.deleteExpenseInteractor = deleteExpenseInteractor;
    }

    public void execute(String expenseId) {
        DeleteExpenseInputData inputData = new DeleteExpenseInputData(expenseId);
        deleteExpenseInteractor.execute(inputData);
    }
}
