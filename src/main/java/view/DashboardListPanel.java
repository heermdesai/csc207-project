package view;

import interface_adapter.view_dashboard.ViewDashboardState;
import interface_adapter.view_dashboard.ViewDashboardViewModel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * A list on the home dashboard that redraws itself whenever the dashboard view model changes.
 */
abstract class DashboardListPanel extends JPanel implements PropertyChangeListener {

    private final ViewDashboardViewModel viewModel;
    private final JPanel list = new JPanel();
    private final String emptyMessage;

    DashboardListPanel(ViewDashboardViewModel viewModel, String emptyMessage) {
        this.viewModel = viewModel;
        this.emptyMessage = emptyMessage;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setOpaque(false);
        this.list.setLayout(new BoxLayout(this.list, BoxLayout.Y_AXIS));
        this.list.setOpaque(false);
        final JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(this.list, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        show(List.of());
    }

    abstract List<JComponent> rows(ViewDashboardState state);

    static JPanel row(JComponent left, JComponent right) {
        final JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(9, 0, 9, 0)));
        row.add(left, BorderLayout.CENTER);
        if (right != null) {
            row.add(right, BorderLayout.EAST);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private void show(List<JComponent> rows) {
        this.list.removeAll();
        if (rows.isEmpty()) {
            this.list.add(AuthLayout.text(this.emptyMessage, Font.PLAIN, 13f, Theme.MUTED));
        }
        for (JComponent row : rows) {
            this.list.add(row);
        }
        this.list.revalidate();
        this.list.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final ViewDashboardState state = this.viewModel.getState();
        if (state.getErrorMessage() != null) {
            this.list.removeAll();
            this.list.add(AuthLayout.text(state.getErrorMessage(), Font.PLAIN, 13f, Theme.ERROR));
            this.list.revalidate();
            this.list.repaint();
        }
        else {
            show(rows(state));
        }
    }
}
