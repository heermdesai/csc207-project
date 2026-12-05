package use_case.delete_expense;

import entity.Expense;

/**
 * The Delete Expense use case: check the expense exists, then delete it.
 */
public class DeleteExpenseInteractor implements DeleteExpenseInputBoundary {
    private final DeleteExpenseDataAccessInterface dataAccessObject;
    private final DeleteExpenseOutputBoundary presenter;

    /**
     * Creates a new delete expense interactor.
     * @param dataAccessObject the data access object
     * @param presenter the presenter
     */
    public DeleteExpenseInteractor(DeleteExpenseDataAccessInterface dataAccessObject,
                                   DeleteExpenseOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteExpenseInputData input) {
        // 1. Find the expense
        final Expense expense = this.dataAccessObject.getExpense(input.getExpenseId());
        if (expense == null) {
            this.presenter.prepareFailView("This expense no longer exists.");
        }
        else {
            // 2. Delete it
            this.dataAccessObject.deleteExpense(expense.getId());

            // 3. Tell the presenter
            final DeleteExpenseOutputData outputData = new DeleteExpenseOutputData(expense.getId(),
                    expense.getDescription());
            this.presenter.prepareSuccessView(outputData);
        }
    }
}
