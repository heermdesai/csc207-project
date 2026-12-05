package use_case.load_expenses;

/**
 * What the controller calls. The interactor implements this.
 */
public interface LoadExpensesInputBoundary {
    /**
     * Runs the Load Expenses use case.
     * @param inputData what the user entered
     */
    void execute(LoadExpensesInputData inputData);
}
