package view;

import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.delete_group.DeleteGroupController;
import interface_adapter.delete_group.DeleteGroupState;
import interface_adapter.delete_group.DeleteGroupViewModel;
import interface_adapter.load_expenses.LoadExpensesController;
import interface_adapter.view_balances.ViewBalancesController;
import interface_adapter.view_balances.ViewBalancesState;
import interface_adapter.view_balances.ViewBalancesViewModel;
import interface_adapter.view_members.ViewMembersState;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import interface_adapter.settle_up.SettleUpController;

/**
 * The screen for one group: members, balances, and the Add expense, Settle up and Delete group buttons.
 */
public class GroupView extends JPanel implements PropertyChangeListener {

    static final Color OWED = new Color(30, 120, 70);
    private static final int GAP = 20;
    private static final Dimension EXPENSE_DIALOG_SIZE = new Dimension(960, 620);

    private final ViewBalancesViewModel viewBalancesViewModel;
    private final JLabel nameLabel = AuthLayout.text(" ", Font.BOLD, 28f, Theme.INK);
    private final JLabel detailsLabel = AuthLayout.text(" ", Font.PLAIN, 14f, Theme.MUTED);
    private final JPanel membersList = AuthLayout.formColumn();
    private final JPanel balancesList = AuthLayout.formColumn();
    private final JLabel balancesNote = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final PrimaryButton addExpenseButton = new PrimaryButton("+ Add expense");
    private final SecondaryButton settleUpButton =
        new SecondaryButton("Settle up", Theme.INK, Theme.BORDER, Theme.LIME_SOFT);
    private SettleUpView settleUpView;
    private SettleUpController settleUpController;

    private ViewBalancesController viewBalancesController;
    private LoadExpensesController loadExpensesController;
    private DeleteGroupController deleteGroupController;
    private AddExpenseView addExpenseView;
    private AddExpenseViewModel addExpenseViewModel;
    private Runnable onBack = () -> { };
    private String groupId;
    private String currentEmail;
    private ViewMembersState.GroupRow group;

    /**
     * Creates a new group view.
     * @param viewBalancesViewModel the view model for view balances
     */
    public GroupView(ViewBalancesViewModel viewBalancesViewModel) {
        this.viewBalancesViewModel = viewBalancesViewModel;
        viewBalancesViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(0, 28));
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(28, 40, 36, 40));
        add(header(), BorderLayout.NORTH);
        add(cards(), BorderLayout.CENTER);
    }

    private JPanel header() {
        final SecondaryButton back = new SecondaryButton("\u2190 All groups", Theme.INK, Theme.BORDER, Theme.LIME_SOFT);
        back.setPreferredSize(new Dimension(130, 36));
        back.addActionListener(evt -> this.onBack.run());
        final JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backRow.setOpaque(false);
        backRow.setAlignmentX(LEFT_ALIGNMENT);
        backRow.add(back);

        final JPanel titles = AuthLayout.formColumn();
        titles.add(backRow);
        titles.add(Box.createVerticalStrut(18));
        titles.add(this.nameLabel);
        titles.add(Box.createVerticalStrut(6));
        titles.add(this.detailsLabel);

        this.addExpenseButton.setPreferredSize(new Dimension(160, 40));
        this.addExpenseButton.addActionListener(evt -> openAddExpense());
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        final SecondaryButton deleteButton = new SecondaryButton("Delete group", Theme.ERROR, Theme.BORDER,
                Theme.CANVAS);
        deleteButton.setPreferredSize(new Dimension(130, 40));
        deleteButton.addActionListener(evt -> confirmDeleteGroup());
        buttons.add(deleteButton);
        buttons.add(new CopyButton("Copy code", 120, 40, this::openJoinCode));

        this.settleUpButton.setPreferredSize(new Dimension(130, 40));
        this.settleUpButton.setEnabled(false);
        this.settleUpButton.addActionListener(evt -> openSettleUp());

        buttons.add(this.settleUpButton);
        buttons.add(this.addExpenseButton);
        final JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(buttons, BorderLayout.SOUTH);

        final JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.CENTER);
        top.add(actions, BorderLayout.EAST);
        return top;
    }

    private JPanel cards() {
        final JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        final GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;

        c.gridx = 0;
        c.weightx = 0.55;
        c.insets = new Insets(0, 0, 0, GAP);
        final JPanel balances = new JPanel(new BorderLayout(0, 12));
        balances.setOpaque(false);
        balances.add(scroll(this.balancesList), BorderLayout.CENTER);
        balances.add(this.balancesNote, BorderLayout.SOUTH);
        grid.add(card("Balances", balances), c);

        c.gridx = 1;
        c.weightx = 0.45;
        c.insets = new Insets(0, 0, 0, 0);
        grid.add(card("Members", scroll(this.membersList)), c);
        return grid;
    }

    private static JScrollPane scroll(JComponent content) {
        final JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(content, BorderLayout.NORTH);
        final JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    private static JPanel card(String title, JComponent content) {
        final RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(AuthLayout.text(title, Font.BOLD, 16f, Theme.INK), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(1, 1));
        return card;
    }

    /**
     * Sets the load expenses controller.
     * @param loadExpensesController the new load expenses controller
     */
    public void setLoadExpensesController(LoadExpensesController loadExpensesController) {
        this.loadExpensesController = loadExpensesController;
    }

    /** Connects the Delete group button to the Delete Group use case. */
    public void setDeleteGroup(DeleteGroupController controller, DeleteGroupViewModel viewModel) {
        this.deleteGroupController = controller;
        viewModel.addPropertyChangeListener(evt -> showDeleteResult(viewModel.getState()));
    }

    private void confirmDeleteGroup() {
        if (this.deleteGroupController != null && this.group != null) {
            final int answer = JOptionPane.showConfirmDialog(this,
                    "Delete \u201c" + this.group.getName() + "\u201d? Its expenses are removed for everyone, "
                            + "and this can't be undone.",
                    "Delete group", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                this.deleteGroupController.execute(this.groupId, this.currentEmail);
            }
        }
    }

    private void showDeleteResult(DeleteGroupState state) {
        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage(), "Delete group",
                    JOptionPane.ERROR_MESSAGE);
        }
        else if (state.getDeletedGroupName() != null) {
            this.group = null;
            this.groupId = null;
            this.onBack.run();
        }
    }

    /**
     * Sets the view balances controller.
     * @param viewBalancesController the new view balances controller
     */
    public void setViewBalancesController(ViewBalancesController viewBalancesController) {
        this.viewBalancesController = viewBalancesController;
    }

    /**
     * Connects the add expense view.
     * @param addExpenseView the add expense view
     * @param addExpenseViewModel the view model for add expense
     */
    public void setAddExpenseView(AddExpenseView addExpenseView, AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseView = addExpenseView;
        this.addExpenseViewModel = addExpenseViewModel;
    }

    /**
     * Connects the settle up view.
     * @param settleUpView the settle up view
     * @param settleUpController the controller for settle up
     */
    public void setSettleUpView(SettleUpView settleUpView, SettleUpController settleUpController) {
        this.settleUpView = settleUpView;
        this.settleUpController = settleUpController;
    }

    /**
     * Sets the on back.
     * @param onBack the new on back
     */
    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    /**
     * Returns the open group id.
     * @return the open group id
     */
    public String getOpenGroupId() {
        return this.groupId;
    }

    /**
     * Opens.
     * @param group the group
     * @param email the email
     */
    public void open(ViewMembersState.GroupRow group, String email) {
        final boolean sameGroup = group.getGroupId().equals(this.groupId);
        this.group = group;
        this.groupId = group.getGroupId();
        this.currentEmail = email;
        this.nameLabel.setText(group.getName());
        this.detailsLabel.setText(group.getDetails());
        showMembers(group.getMemberEmails());
        prepareAddExpense(group.getMemberEmails(), group.getMemberNames(), group.getBaseCurrency(), sameGroup);
        if (this.loadExpensesController != null) {
            this.loadExpensesController.execute(this.groupId);
        }
        this.addExpenseButton.setEnabled(this.addExpenseView != null);
        this.settleUpButton.setEnabled(this.settleUpView != null);
        if (!sameGroup) {
            this.balancesList.removeAll();
            this.balancesNote.setText(" ");
        }
        refreshBalances();
    }

    private void showMembers(List<String> memberEmails) {
        this.membersList.removeAll();
        for (String email : memberEmails) {
            this.membersList.add(personRow(email, null, Theme.MUTED));
        }
        this.membersList.revalidate();
        this.membersList.repaint();
    }

    private JPanel personRow(String email, String right, Color rightColor) {
        final JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 0, 10, 0)));
        String name = email;
        if (this.group != null) {
            name = this.group.getNameFor(email);
        }
        row.add(avatar(name), BorderLayout.WEST);
        final JPanel who = AuthLayout.formColumn();
        String shownName = name;
        if (email.equalsIgnoreCase(this.currentEmail)) {
            shownName = name + " (you)";
        }
        who.add(AuthLayout.text(shownName, Font.BOLD, 13f, Theme.INK));
        if (!name.equals(email)) {
            who.add(AuthLayout.text(email, Font.PLAIN, 11f, Theme.MUTED));
        }
        row.add(who, BorderLayout.CENTER);
        if (right != null) {
            row.add(AuthLayout.text(right, Font.BOLD, 13f, rightColor), BorderLayout.EAST);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    /** Returns the open group's join code, or null when no group is open. */
    private String openJoinCode() {
        String code = null;
        if (this.group != null) {
            code = this.group.getJoinCode();
        }
        return code;
    }

    private static JComponent avatar(String name) {
        final RoundedPanel circle = new RoundedPanel(new BorderLayout(), 28, Theme.LIME_SOFT, null);
        circle.setPreferredSize(new Dimension(28, 28));
        String initial = "?";
        if (!name.isEmpty()) {
            initial = name.substring(0, 1).toUpperCase(Locale.ROOT);
        }
        final JLabel letter = AuthLayout.text(initial, Font.BOLD, 12f, Theme.INK);
        letter.setHorizontalAlignment(JLabel.CENTER);
        circle.add(letter, BorderLayout.CENTER);
        return circle;
    }

    private void prepareAddExpense(List<String> memberEmails, Map<String, String> memberNames,
                                   String baseCurrency, boolean sameGroup) {
        if (this.addExpenseViewModel != null) {
            final AddExpenseState state = this.addExpenseViewModel.getState();
            state.setGroupId(this.groupId);
            state.setBaseCurrency(baseCurrency);
            state.setMemberEmails(memberEmails);
            state.setMemberNames(memberNames);
            if (!sameGroup) {
                state.clearExpenses();
            }
            state.setErrorMessage(null);
            state.setSuccessMessage(null);
            this.addExpenseViewModel.setState(state);
            this.addExpenseViewModel.firePropertyChanged();
        }
    }

    private void openAddExpense() {
        if (this.addExpenseView != null) {
            final AddExpenseState current = this.addExpenseViewModel.getState();
            prepareAddExpense(current.getMemberEmails(), current.getMemberNames(), current.getBaseCurrency(), true);
            final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Add expense",
                    JDialog.ModalityType.APPLICATION_MODAL);
            dialog.setContentPane(this.addExpenseView);
            dialog.setSize(EXPENSE_DIALOG_SIZE);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            refreshBalances();
        }
    }

    private void openSettleUp() {
        if (this.settleUpView != null && this.groupId != null) {
            this.settleUpView.setGroupId(this.groupId);
            this.settleUpController.suggestTransfers(this.groupId);
            final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Settle up",
                    JDialog.ModalityType.APPLICATION_MODAL);
            dialog.setContentPane(this.settleUpView);
            dialog.setSize(EXPENSE_DIALOG_SIZE);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            refreshBalances();
        }
    }

    private void refreshBalances() {
        if (this.viewBalancesController != null && this.groupId != null) {
            this.viewBalancesController.execute(this.groupId);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final ViewBalancesState state = this.viewBalancesViewModel.getState();
        this.balancesList.removeAll();
        if (state.getError() != null) {
            this.balancesNote.setForeground(Theme.ERROR);
            this.balancesNote.setText(state.getError());
        }
        else {
            for (String line : state.getBalanceLines()) {
                this.balancesList.add(balanceRow(line));
            }
            this.balancesNote.setForeground(Theme.MUTED);
            String note = "Green means they get money back, red means they owe.";
            if (state.isAllSettledUp()) {
                note = "Everyone is settled up.";
            }
            this.balancesNote.setText(note);
        }
        this.balancesList.revalidate();
        this.balancesList.repaint();
    }

    private JPanel balanceRow(String line) {
        final int split = line.lastIndexOf(": ");
        if (split < 0) {
            return personRow(line, null, Theme.MUTED);
        }
        final String email = line.substring(0, split);
        final String amount = line.substring(split + 2).trim();
        return personRow(email, describe(amount), colourFor(amount));
    }

    static String describe(String amount) {
        if (isZero(amount)) {
            return "settled up";
        }
        if (amount.startsWith("-")) {
            return "owes " + amount.substring(1);
        }
        return "gets back " + amount;
    }

    private static Color colourFor(String amount) {
        if (isZero(amount)) {
            return Theme.MUTED;
        }
        Color color = OWED;
        if (amount.startsWith("-")) {
            color = Theme.ERROR;
        }
        return color;
    }

    private static boolean isZero(String amount) {
        final String number = amount.split(" ")[0];
        try {
            return new BigDecimal(number).signum() == 0;
        }
        catch (NumberFormatException ex) {
            return false;
        }
    }
}
