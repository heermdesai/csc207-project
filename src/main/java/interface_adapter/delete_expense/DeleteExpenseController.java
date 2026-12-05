package interface_adapter.delete_expense;

import use_case.delete_expense.DeleteExpenseInputBoundary;
import use_case.delete_expense.DeleteExpenseInputData;

/**
 * Starts the Delete Expense use case for the selected expense.
 */
public class DeleteExpenseController {
    private final DeleteExpenseInputBoundary deleteExpenseInteractor;

    /**
     * Creates a new delete expense controller.
     * @param deleteExpenseInteractor the delete expense interactor
     */
    public DeleteExpenseController(DeleteExpenseInputBoundary deleteExpenseInteractor) {
        this.deleteExpenseInteractor = deleteExpenseInteractor;
    }

    /**
     * Starts the Delete Expense use case with what the user entered.
     * @param expenseId the expense id
     */
    public void execute(String expenseId) {
        final DeleteExpenseInputData inputData = new DeleteExpenseInputData(expenseId);
        this.deleteExpenseInteractor.execute(inputData);
    }
}
