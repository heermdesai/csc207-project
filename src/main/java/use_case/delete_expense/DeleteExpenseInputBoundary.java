package use_case.delete_expense;

/**
 * What the controller calls. The interactor implements this.
 */
public interface DeleteExpenseInputBoundary {
    /**
     * Runs the Delete Expense use case.
     * @param inputData what the user entered
     */
    void execute(DeleteExpenseInputData inputData);
}
