package view;

import interface_adapter.view_dashboard.ViewDashboardState;
import interface_adapter.view_dashboard.ViewDashboardViewModel;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

/**
 * The dashboard list of the user's balance in each group.
 */
class BalanceSummaryPanel extends DashboardListPanel {

    BalanceSummaryPanel(ViewDashboardViewModel viewModel) {
        super(viewModel, "Who owes whom will show up here.");
    }

    @Override
    List<JComponent> rows(ViewDashboardState state) {
        final List<JComponent> rows = new ArrayList<>();
        for (ViewDashboardState.BalanceRow balance : state.getBalances()) {
            rows.add(row(AuthLayout.text(balance.getGroupName(), Font.BOLD, 13f, Theme.INK),
                    AuthLayout.text(balance.getText(), Font.BOLD, 12f, colourFor(balance.getSign()))));
        }
        return rows;
    }

    static Color colourFor(int sign) {
        if (sign > 0) {
            return GroupView.OWED;
        }
        if (sign < 0) {
            return Theme.ERROR;
        }
        return Theme.MUTED;
    }
}
