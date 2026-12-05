package interface_adapter.delete_expense;

import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import use_case.delete_expense.DeleteExpenseOutputBoundary;
import use_case.delete_expense.DeleteExpenseOutputData;

/**
 * Removes the deleted expense's row from the expenses screen.
 * Uses the Add Expense view model because the expense list lives on that screen.
 */
public class DeleteExpensePresenter implements DeleteExpenseOutputBoundary {
    private final AddExpenseViewModel addExpenseViewModel;

    /**
     * Creates a new delete expense presenter.
     * @param addExpenseViewModel the view model for add expense
     */
    public DeleteExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteExpenseOutputData outputData) {
        final AddExpenseState state = this.addExpenseViewModel.getState();
        final int row = state.getExpenseIds().indexOf(outputData.getExpenseId());
        if (row != -1) {
            state.removeExpenseAt(row);
        }
        state.setErrorMessage(null);
        state.setSuccessMessage("Deleted " + outputData.getDescription() + ".");
        this.addExpenseViewModel.setState(state);
        this.addExpenseViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final AddExpenseState state = this.addExpenseViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        this.addExpenseViewModel.setState(state);
        this.addExpenseViewModel.firePropertyChanged();
    }
}
