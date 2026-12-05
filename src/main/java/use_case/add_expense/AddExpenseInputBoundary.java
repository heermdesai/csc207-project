package use_case.add_expense;

/**
 * What the controller calls. The interactor implements this.
 */
public interface AddExpenseInputBoundary {
    /**
     * Runs the Add Expense use case.
     * @param inputData what the user entered
     */
    void execute(AddExpenseInputData inputData);
}
