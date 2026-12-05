package use_case.delete_expense;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface DeleteExpenseOutputBoundary {
    /**
     * Shows the result of a successful Delete Expense.
     * @param outputData the result to show
     */
    void prepareSuccessView(DeleteExpenseOutputData outputData);

    /**
     * Shows why Delete Expense failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
