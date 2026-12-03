package interface_adapter.edit_expense;

import interface_adapter.add_expense.AddExpensePresenter;
import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.add_expense.ExpenseFormValues;
import use_case.edit_expense.EditExpenseOutputBoundary;
import use_case.edit_expense.EditExpenseOutputData;

import java.util.ArrayList;

/**
 * Redraws the edited expense's row on the expenses screen.
 * Uses the Add Expense view model because the expense list lives on that screen.
 */
public class EditExpensePresenter implements EditExpenseOutputBoundary {
    private final AddExpenseViewModel addExpenseViewModel;

    public EditExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
    }

    @Override
    public void prepareSuccessView(EditExpenseOutputData outputData) {
        String row = AddExpensePresenter.formatRow(outputData.getDescription(), outputData.getOriginalAmount(),
                outputData.getOriginalCurrency(), outputData.getAmount(), outputData.getCurrency(),
                outputData.getPayerEmail(), outputData.getShares());
        ExpenseFormValues values = new ExpenseFormValues(outputData.getDescription(),
                outputData.getOriginalAmount().toPlainString(), outputData.getOriginalCurrency(),
                outputData.getPayerEmail(),
                new ArrayList<>(outputData.getShares().keySet()));

        AddExpenseState state = addExpenseViewModel.getState();
        int i = state.getExpenseIds().indexOf(outputData.getExpenseId());
        if (i != -1) {
            state.replaceExpenseAt(i, row, values);
        }
        state.setErrorMessage(null);
        state.setSuccessMessage("Updated " + outputData.getDescription() + ".");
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
