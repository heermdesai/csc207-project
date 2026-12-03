package interface_adapter.load_expenses;

import interface_adapter.add_expense.AddExpensePresenter;
import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.add_expense.ExpenseFormValues;
import use_case.load_expenses.ExpenseSummary;
import use_case.load_expenses.LoadExpensesOutputBoundary;
import use_case.load_expenses.LoadExpensesOutputData;

import java.util.ArrayList;

/**
 * Fills the expense list (on the Add Expense screen) with the group's saved expenses.
 */
public class LoadExpensesPresenter implements LoadExpensesOutputBoundary {
    private final AddExpenseViewModel addExpenseViewModel;

    public LoadExpensesPresenter(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
    }

    @Override
    public void prepareSuccessView(LoadExpensesOutputData outputData) {
        AddExpenseState state = addExpenseViewModel.getState();
        state.clearExpenses();
        for (ExpenseSummary expense : outputData.getExpenses()) {
            String row = AddExpensePresenter.formatRow(expense.getDescription(), expense.getOriginalAmount(),
                    expense.getOriginalCurrency(), expense.getAmount(), expense.getCurrency(),
                    expense.getPayerEmail(), expense.getShares());
            ExpenseFormValues values = new ExpenseFormValues(expense.getDescription(),
                    expense.getOriginalAmount().toPlainString(), expense.getOriginalCurrency(),
                    expense.getPayerEmail(),
                    new ArrayList<>(expense.getShares().keySet()));
            state.addExpenseRow(row);
            state.addExpenseId(expense.getExpenseId());
            state.addExpenseValues(values);
        }
        addExpenseViewModel.setState(state);
        addExpenseViewModel.firePropertyChanged();
    }
}
