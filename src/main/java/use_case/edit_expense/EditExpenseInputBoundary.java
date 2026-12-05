package use_case.edit_expense;

/**
 * What the controller calls. The interactor implements this.
 */
public interface EditExpenseInputBoundary {
    /**
     * Runs the Edit Expense use case.
     * @param inputData what the user entered
     */
    void execute(EditExpenseInputData inputData);
}
