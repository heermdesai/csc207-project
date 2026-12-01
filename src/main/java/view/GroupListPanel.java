package view;

import interface_adapter.view_members.ViewMembersState;
import interface_adapter.view_members.ViewMembersViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The "Your groups" list on the home screen: each group with its code and members.
 */
public class GroupListPanel extends JPanel implements PropertyChangeListener {

    private static final int TEXT_WIDTH = 520;

    private final ViewMembersViewModel viewMembersViewModel;
    private final JPanel list = new JPanel();

    public GroupListPanel(ViewMembersViewModel viewMembersViewModel) {
        this.viewMembersViewModel = viewMembersViewModel;
        viewMembersViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        final JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        showMessage("Groups you create or join will show up here.");
    }

    private void showMessage(String message) {
        list.removeAll();
        list.add(AuthLayout.text(message, Font.PLAIN, 13f, Theme.MUTED));
        refresh();
    }

    private JPanel row(ViewMembersState.GroupRow group) {
        final JPanel row = AuthLayout.formColumn();
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 0, 12, 0)));
        row.add(AuthLayout.text(group.getName(), Font.BOLD, 15f, Theme.INK));
        row.add(Box.createVerticalStrut(4));
        row.add(AuthLayout.text(group.getDetails(), Font.PLAIN, 12f, Theme.MUTED));
        row.add(Box.createVerticalStrut(6));
        row.add(AuthLayout.wrapped(group.getMembers(), Font.PLAIN, 13f, Theme.INK, TEXT_WIDTH));
        if (group.getInviteHint() != null) {
            row.add(Box.createVerticalStrut(6));
            row.add(AuthLayout.text(group.getInviteHint(), Font.PLAIN, 12f, Theme.MUTED));
        }
        return row;
    }

    private void refresh() {
        list.revalidate();
        list.repaint();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final ViewMembersState state = viewMembersViewModel.getState();
        if (state.getErrorMessage() != null) {
            showMessage(state.getErrorMessage());
            return;
        }
        if (state.getGroups().isEmpty()) {
            showMessage("You're not in any groups yet. Create one or join with a code.");
            return;
        }
        list.removeAll();
        for (ViewMembersState.GroupRow group : state.getGroups()) {
            list.add(row(group));
        }
        refresh();
    }
}
