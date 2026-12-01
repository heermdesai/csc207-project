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

public class ViewDashboardPresenter implements ViewDashboardOutputBoundary {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    private static final String SEPARATOR = " · ";

    private final ViewDashboardViewModel viewDashboardViewModel;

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
            final String payer = expense.isPaidByYou() ? "You" : expense.getPayerName();
            final String details = payer + " paid " + expense.getAmount().setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + " " + expense.getCurrency() + SEPARATOR + expense.getGroupName()
                    + SEPARATOR + DATE.format(expense.getDate());
            expenses.add(new ViewDashboardState.ExpenseRow(expense.getDescription(), details));
        }

        final ViewDashboardState state = viewDashboardViewModel.getState();
        state.setBalances(balances);
        state.setRecentExpenses(expenses);
        state.setErrorMessage(null);
        viewDashboardViewModel.setState(state);
        viewDashboardViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ViewDashboardState state = viewDashboardViewModel.getState();
        state.setBalances(new ArrayList<>());
        state.setRecentExpenses(new ArrayList<>());
        state.setErrorMessage(errorMessage);
        viewDashboardViewModel.setState(state);
        viewDashboardViewModel.firePropertyChanged();
    }
}
