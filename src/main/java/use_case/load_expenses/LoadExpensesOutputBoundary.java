package use_case.load_expenses;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface LoadExpensesOutputBoundary {
    void prepareSuccessView(LoadExpensesOutputData outputData);
}
