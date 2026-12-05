package view;

import interface_adapter.view_dashboard.ViewDashboardState;
import interface_adapter.view_dashboard.ViewDashboardViewModel;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * The dashboard list of the most recent expenses across the user's groups.
 */
class RecentExpensesPanel extends DashboardListPanel {

    RecentExpensesPanel(ViewDashboardViewModel viewModel) {
        super(viewModel, "Expenses added to your groups will show up here.");
    }

    @Override
    List<JComponent> rows(ViewDashboardState state) {
        final List<JComponent> rows = new ArrayList<>();
        for (ViewDashboardState.ExpenseRow expense : state.getRecentExpenses()) {
            final JPanel text = AuthLayout.formColumn();
            text.add(AuthLayout.text(expense.getTitle(), Font.BOLD, 13f, Theme.INK));
            text.add(Box.createVerticalStrut(2));
            text.add(AuthLayout.text(expense.getDetails(), Font.PLAIN, 12f, Theme.MUTED));
            rows.add(row(text, null));
        }
        return rows;
    }
}
