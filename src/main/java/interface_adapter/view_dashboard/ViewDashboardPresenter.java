package interface_adapter.view_dashboard;

import use_case.view_dashboard.GroupBalanceData;
import use_case.view_dashboard.RecentExpenseData;
import use_case.view_dashboard.ViewDashboardOutputBoundary;
import use_case.view_dashboard.ViewDashboardOutputData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Presenter for the View Dashboard use case: turns balances and recent expenses into text for the home screen.
 */
public class ViewDashboardPresenter implements ViewDashboardOutputBoundary {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final String SEPARATOR = " \u00b7 ";

    private final ViewDashboardViewModel viewDashboardViewModel;

    /**
     * Creates a new view dashboard presenter.
     * @param viewDashboardViewModel the view model for view dashboard
     */
    public ViewDashboardPresenter(ViewDashboardViewModel viewDashboardViewModel) {
        this.viewDashboardViewModel = viewDashboardViewModel;
    }

    @Override
    public void prepareSuccessView(ViewDashboardOutputData outputData) {
        final List<ViewDashboardState.BalanceRow> balances = new ArrayList<>();
        for (GroupBalanceData group : outputData.getBalances()) {
            final BigDecimal amount = group.getBalance().setScale(2, RoundingMode.HALF_UP);
            final String money = amount.abs().toPlainString() + " " + group.getCurrency();
            final String text;
            if (amount.signum() > 0) {
                text = "You get back " + money;
            }
            else if (amount.signum() < 0) {
                text = "You owe " + money;
            }
            else {
                text = "Settled up";
            }
            balances.add(new ViewDashboardState.BalanceRow(group.getGroupName(), text, amount.signum()));
        }

        final List<ViewDashboardState.ExpenseRow> expenses = new ArrayList<>();
        for (RecentExpenseData expense : outputData.getRecentExpenses()) {
            String payer = expense.getPayerName();
            if (expense.isPaidByYou()) {
                payer = "You";
            }
            final String details = payer + " paid " + expense.getAmount().setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + " " + expense.getCurrency() + SEPARATOR + expense.getGroupName()
                    + SEPARATOR + DATE.format(expense.getDate());
            expenses.add(new ViewDashboardState.ExpenseRow(expense.getDescription(), details));
        }

        final ViewDashboardState state = this.viewDashboardViewModel.getState();
        state.setBalances(balances);
        state.setRecentExpenses(expenses);
        state.setErrorMessage(null);
        this.viewDashboardViewModel.setState(state);
        this.viewDashboardViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ViewDashboardState state = this.viewDashboardViewModel.getState();
        state.setBalances(new ArrayList<>());
        state.setRecentExpenses(new ArrayList<>());
        state.setErrorMessage(errorMessage);
        this.viewDashboardViewModel.setState(state);
        this.viewDashboardViewModel.firePropertyChanged();
    }
}
