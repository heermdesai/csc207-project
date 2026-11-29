package use_case.delete_expense;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface DeleteExpenseOutputBoundary {
    void prepareSuccessView(DeleteExpenseOutputData outputData);

    void prepareFailView(String errorMessage);
}
