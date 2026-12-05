package use_case.edit_expense;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface EditExpenseOutputBoundary {
    /**
     * Shows the result of a successful Edit Expense.
     * @param outputData the result to show
     */
    void prepareSuccessView(EditExpenseOutputData outputData);

    /**
     * Shows why Edit Expense failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
