package use_case.delete_expense;

import entity.Expense;

/**
 * The Delete Expense use case: check the expense exists, then delete it.
 */
public class DeleteExpenseInteractor implements DeleteExpenseInputBoundary {
    private final DeleteExpenseDataAccessInterface dataAccessObject;
    private final DeleteExpenseOutputBoundary presenter;

    public DeleteExpenseInteractor(DeleteExpenseDataAccessInterface dataAccessObject,
                                   DeleteExpenseOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteExpenseInputData input) {
        // 1. Find the expense
        Expense expense = dataAccessObject.getExpense(input.getExpenseId());
        if (expense == null) {
            presenter.prepareFailView("This expense no longer exists.");
            return;
        }

        // 2. Delete it
        dataAccessObject.deleteExpense(expense.getId());

        // 3. Tell the presenter
        DeleteExpenseOutputData outputData = new DeleteExpenseOutputData(expense.getId(),
                expense.getDescription());
        presenter.prepareSuccessView(outputData);
    }
}
