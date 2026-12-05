package use_case.load_expenses;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface LoadExpensesOutputBoundary {
    /**
     * Shows the result of a successful Load Expenses.
     * @param outputData the result to show
     */
    void prepareSuccessView(LoadExpensesOutputData outputData);
}
