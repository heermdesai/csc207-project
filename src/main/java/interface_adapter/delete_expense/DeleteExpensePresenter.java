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

    public DeleteExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteExpenseOutputData outputData) {
        AddExpenseState state = addExpenseViewModel.getState();
        int row = state.getExpenseIds().indexOf(outputData.getExpenseId());
        if (row != -1) {
            state.removeExpenseAt(row);
        }
        state.setErrorMessage(null);
        state.setSuccessMessage("Deleted " + outputData.getDescription() + ".");
        addExpenseViewModel.setState(state);
        addExpenseViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        AddExpenseState state = addExpenseViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        addExpenseViewModel.setState(state);
        addExpenseViewModel.firePropertyChanged();
    }
}
