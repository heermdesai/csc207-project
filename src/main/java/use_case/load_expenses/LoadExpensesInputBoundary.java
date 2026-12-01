package use_case.load_expenses;

/**
 * What the controller calls. The interactor implements this.
 */
public interface LoadExpensesInputBoundary {
    void execute(LoadExpensesInputData inputData);
}
