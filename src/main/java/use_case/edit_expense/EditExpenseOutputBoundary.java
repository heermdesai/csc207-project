package use_case.edit_expense;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface EditExpenseOutputBoundary {
    void prepareSuccessView(EditExpenseOutputData outputData);

    void prepareFailView(String errorMessage);
}
