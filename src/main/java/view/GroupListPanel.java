package view;

import interface_adapter.view_members.ViewMembersState;
import interface_adapter.view_members.ViewMembersViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;

/**
 * The "Your groups" list on the home screen: each group with its code and members.
 */
public class GroupListPanel extends JPanel implements PropertyChangeListener {

    private static final int TEXT_WIDTH = 520;

    private final ViewMembersViewModel viewMembersViewModel;
    private final JPanel list = new JPanel();
    private final Consumer<ViewMembersState.GroupRow> onOpen;

    /**
     * Creates a new group list panel.
     * @param viewMembersViewModel the view model for view members
     * @param onOpen the on open
     */
    public GroupListPanel(ViewMembersViewModel viewMembersViewModel, Consumer<ViewMembersState.GroupRow> onOpen) {
        this.viewMembersViewModel = viewMembersViewModel;
        this.onOpen = onOpen;
        viewMembersViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setOpaque(false);
        this.list.setLayout(new BoxLayout(this.list, BoxLayout.Y_AXIS));
        this.list.setOpaque(false);

        final JScrollPane scroll = new JScrollPane(this.list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        showMessage("Groups you create or join will show up here.");
    }

    private void showMessage(String message) {
        this.list.removeAll();
        this.list.add(AuthLayout.text(message, Font.PLAIN, 13f, Theme.MUTED));
        refresh();
    }

    private JPanel row(ViewMembersState.GroupRow group) {
        final JPanel row = AuthLayout.formColumn();
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 0, 12, 0)));
        final JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        titleRow.add(AuthLayout.text(group.getName(), Font.BOLD, 15f, Theme.INK), BorderLayout.WEST);
        titleRow.add(AuthLayout.text("Open \u2192", Font.BOLD, 12f, Theme.MUTED), BorderLayout.EAST);
        titleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, titleRow.getPreferredSize().height));
        row.add(titleRow);
        row.add(Box.createVerticalStrut(4));
        row.add(AuthLayout.text(group.getDetails(), Font.PLAIN, 12f, Theme.MUTED));
        row.add(Box.createVerticalStrut(6));
        row.add(AuthLayout.wrapped(group.getMembers(), Font.PLAIN, 13f, Theme.INK, TEXT_WIDTH));
        if (group.getInviteHint() != null) {
            row.add(Box.createVerticalStrut(6));
            row.add(AuthLayout.text(group.getInviteHint(), Font.PLAIN, 12f, Theme.MUTED));
        }
        makeClickable(row, new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                GroupListPanel.this.onOpen.accept(group);
            }
        });
        row.setToolTipText("Open " + group.getName());
        return row;
    }

    static void makeClickable(Component component, MouseAdapter onClick) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(onClick);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                makeClickable(child, onClick);
            }
        }
    }

    private void refresh() {
        this.list.revalidate();
        this.list.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final ViewMembersState state = this.viewMembersViewModel.getState();
        if (state.getErrorMessage() != null) {
            showMessage(state.getErrorMessage());
        }
        else if (state.getGroups().isEmpty()) {
            showMessage("You're not in any groups yet. Create one or join with a code.");
        }
        else {
            this.list.removeAll();
            for (ViewMembersState.GroupRow group : state.getGroups()) {
                this.list.add(row(group));
            }
            refresh();
        }
    }
}
