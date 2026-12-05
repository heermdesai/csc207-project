package use_case.add_expense;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface AddExpenseOutputBoundary {
    /**
     * Shows the result of a successful Add Expense.
     * @param outputData the result to show
     */
    void prepareSuccessView(AddExpenseOutputData outputData);

    /**
     * Shows why Add Expense failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
