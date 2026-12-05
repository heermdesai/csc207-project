package view;

import interface_adapter.add_expense.AddExpenseController;
import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.add_expense.ExpenseFormValues;
import interface_adapter.delete_expense.DeleteExpenseController;
import interface_adapter.edit_expense.EditExpenseController;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The View for the Add Expense use case.
 */
public class AddExpenseView extends JPanel implements PropertyChangeListener {

    private static final Color SUCCESS = new Color(30, 120, 70);
    private static final int FORM_WIDTH = 380;
    private static final int FIELD_HEIGHT = 44;
    // Currencies people can type an expense in; it is converted to the group's currency
    private static final String[] CURRENCIES = {"CAD", "USD", "EUR", "GBP", "INR", "JPY", "AUD", "MXN", "CHF", "CNY"};
    private static final int ROW_PADDING = 10;
    private static final int HTML_WIDTH_PERCENT = 75;

    private final AddExpenseViewModel addExpenseViewModel;
    private AddExpenseController addExpenseController;
    private DeleteExpenseController deleteExpenseController;
    private EditExpenseController editExpenseController;

    // Editing: which expense is being edited (null = adding a new one)
    private String editingExpenseId = null;
    private final PrimaryButton addButton = new PrimaryButton("Add expense");
    private final SecondaryButton cancelEditButton =
            new SecondaryButton("Cancel edit", Theme.INK, Theme.BORDER, Theme.CANVAS);

    private final JTextField descriptionField = new JTextField();
    private final JTextField amountField = new JTextField();
    private final JComboBox<String> currencyBox = new JComboBox<>(CURRENCIES);
    private String baseCurrency = "";
    private final JComboBox<String> payerBox = new JComboBox<>();
    private final JPanel participantsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    private final List<JCheckBox> participantBoxes = new ArrayList<>();
    private final JLabel messageLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final DefaultListModel<String> expenseListModel = new DefaultListModel<>();
    private final JList<String> expenseList = new JList<>(this.expenseListModel);
    private final JLabel emptyExpenses = AuthLayout.text("No expenses yet.", Font.PLAIN, 13f, Theme.MUTED);

    private List<String> shownMembers = new ArrayList<>();
    private Map<String, String> memberNames = new LinkedHashMap<>();

    /**
     * Creates a new add expense view.
     * @param addExpenseViewModel the view model for add expense
     */
    public AddExpenseView(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
        this.addExpenseViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout(24, 0));
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));
        add(formCard(), BorderLayout.WEST);
        add(expensesCard(), BorderLayout.CENTER);
    }

    private JPanel formCard() {
        this.addButton.addActionListener(event -> submit());
        this.cancelEditButton.addActionListener(event -> cancelEdit());
        this.cancelEditButton.setVisible(false);
        this.amountField.addActionListener(event -> submit());

        this.currencyBox.setFont(Theme.font(Font.PLAIN, 14f));
        this.currencyBox.setAlignmentX(LEFT_ALIGNMENT);
        this.currencyBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));

        this.payerBox.setFont(Theme.font(Font.PLAIN, 14f));
        this.payerBox.setAlignmentX(LEFT_ALIGNMENT);
        this.payerBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
        final ListCellRenderer<? super String> defaultPayerRenderer = this.payerBox.getRenderer();
        this.payerBox.setRenderer((list, email, index, selected, focused) -> defaultPayerRenderer
                .getListCellRendererComponent(list, nameFor(email), index, selected, focused));
        this.participantsPanel.setOpaque(false);
        this.participantsPanel.setAlignmentX(LEFT_ALIGNMENT);

        final JPanel form = AuthLayout.formColumn();
        form.add(AuthLayout.heading("Add expense", "Split equally between the people involved."));
        form.add(Box.createVerticalStrut(20));
        form.add(AuthLayout.field("Description", new InputField(this.descriptionField), null));
        form.add(Box.createVerticalStrut(14));
        form.add(AuthLayout.field("Amount", new InputField(this.amountField), null));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Currency", this.currencyBox));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Paid by", this.payerBox));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Split between", this.participantsPanel));
        form.add(Box.createVerticalStrut(14));
        form.add(this.messageLabel);
        form.add(Box.createVerticalStrut(12));
        form.add(this.addButton);
        form.add(Box.createVerticalStrut(8));
        form.add(this.cancelEditButton);

        final RoundedPanel card = new RoundedPanel(new BorderLayout(), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        card.add(form, BorderLayout.NORTH);
        card.setPreferredSize(new Dimension(FORM_WIDTH + 48, 0));
        return card;
    }

    private JPanel expensesCard() {
        final JList<String> list = this.expenseList;
        list.setCellRenderer(expenseRowRenderer());
        list.setOpaque(false);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                list.setFixedCellHeight(1);
                list.setFixedCellHeight(-1);
            }
        });

        final JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        final JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(this.emptyExpenses, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);

        final RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        card.add(AuthLayout.text("Expenses", Font.BOLD, 16f, Theme.INK), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        final SecondaryButton deleteButton =
                new SecondaryButton("Delete selected", Theme.ERROR, Theme.BORDER, Theme.CANVAS);
        deleteButton.addActionListener(event -> deleteSelected());
        final SecondaryButton editButton = new SecondaryButton("Edit selected", Theme.INK, Theme.BORDER, Theme.CANVAS);
        editButton.addActionListener(event -> editSelected());

        final JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(editButton);
        buttons.add(deleteButton);
        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    private ListCellRenderer<String> expenseRowRenderer() {
        return (list, entry, index, selected, focused) -> {
            final String value = withNames(entry);
            final int width = Math.max((list.getWidth() - 8) * HTML_WIDTH_PERCENT / 100, 200);
            final int split = value.indexOf(": ");
            String text = escape(value);
            if (split >= 0) {
                text = "<b>" + escape(value.substring(0, split)) + "</b><br>" + escape(value.substring(split + 2));
            }
            final JLabel row = new JLabel("<html><body style='width:" + width + "px'>" + text + "</body></html>");
            row.setFont(Theme.font(Font.PLAIN, 13f));
            row.setForeground(Theme.INK);
            if (selected) {
                row.setOpaque(true);
                row.setBackground(Theme.CANVAS);
            }
            int topLine = 1;
            if (index == 0) {
                topLine = 0;
            }
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(topLine, 0, 0, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(ROW_PADDING, 0, ROW_PADDING, 0)));
            return row;
        };
    }

    private String nameFor(String email) {
        if (email == null) {
            return null;
        }
        String name = this.memberNames.get(email);
        if (name == null || name.isBlank()) {
            name = email;
        }
        return name;
    }

    private String withNames(String text) {
        String result = text;
        final List<String> emails = new ArrayList<>(this.memberNames.keySet());
        emails.sort(Comparator.comparingInt(String::length).reversed());
        for (String email : emails) {
            result = result.replace(email, nameFor(email));
        }
        return result;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JPanel labelled(String label, JComponent input) {
        final JPanel panel = AuthLayout.formColumn();
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(AuthLayout.text(label, Font.BOLD, 13f, Theme.INK));
        panel.add(Box.createVerticalStrut(8));
        panel.add(input);
        return panel;
    }

    /**
     * The name of this screen in the app's CardLayout.
     * @return the view name
     */
    public String getViewName() {
        return AddExpenseViewModel.VIEW_NAME;
    }

    /**
     * Sets the add expense controller.
     * @param addExpenseController the new add expense controller
     */
    public void setAddExpenseController(AddExpenseController addExpenseController) {
        this.addExpenseController = addExpenseController;
    }

    /**
     * Sets the delete expense controller.
     * @param deleteExpenseController the new delete expense controller
     */
    public void setDeleteExpenseController(DeleteExpenseController deleteExpenseController) {
        this.deleteExpenseController = deleteExpenseController;
    }

    /**
     * Sets the edit expense controller.
     * @param editExpenseController the new edit expense controller
     */
    public void setEditExpenseController(EditExpenseController editExpenseController) {
        this.editExpenseController = editExpenseController;
    }

    /** Runs when "Edit selected" is clicked: fills the form with that expense's values. */
    private void editSelected() {
        final int row = this.expenseList.getSelectedIndex();
        if (row == -1) {
            this.messageLabel.setForeground(Theme.ERROR);
            this.messageLabel.setText("Select an expense to edit.");
        }
        else {
            startEditing(row);
        }
    }

    /**
     * Fills the form with the chosen expense so it can be changed.
     * @param row the expense's position in the list
     */
    private void startEditing(int row) {
        final AddExpenseState state = this.addExpenseViewModel.getState();
        final ExpenseFormValues values = state.getExpenseValues().get(row);

        this.descriptionField.setText(values.getDescription());
        this.amountField.setText(values.getAmount());
        this.currencyBox.setSelectedItem(values.getCurrency());
        this.payerBox.setSelectedItem(values.getPayerEmail());
        for (JCheckBox box : this.participantBoxes) {
            box.setSelected(values.getParticipantEmails().contains(box.getActionCommand()));
        }

        this.editingExpenseId = state.getExpenseIds().get(row);
        this.addButton.setText("Save changes");
        this.cancelEditButton.setVisible(true);
        this.messageLabel.setForeground(Theme.MUTED);
        this.messageLabel.setText("Editing " + values.getDescription() + ". Change it, then click Save changes.");
    }

    /** Runs when "Cancel edit" is clicked: back to adding, nothing changed. */
    private void cancelEdit() {
        stopEditing();
        this.descriptionField.setText("");
        this.amountField.setText("");
        this.currencyBox.setSelectedItem(this.baseCurrency);
        this.messageLabel.setText(" ");
    }

    private void stopEditing() {
        this.editingExpenseId = null;
        this.addButton.setText("Add expense");
        this.cancelEditButton.setVisible(false);
    }

    /** Runs when "Delete selected" is clicked. */
    private void deleteSelected() {
        final int row = this.expenseList.getSelectedIndex();
        if (row == -1) {
            this.messageLabel.setForeground(Theme.ERROR);
            this.messageLabel.setText("Select an expense to delete.");
        }
        else {
            final int answer = JOptionPane.showConfirmDialog(this, "Delete this expense?",
                    "Delete expense", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                final String expenseId = this.addExpenseViewModel.getState().getExpenseIds().get(row);
                this.deleteExpenseController.execute(expenseId);
            }
        }
    }

    private void submit() {
        final List<String> participants = new ArrayList<>();
        for (JCheckBox box : this.participantBoxes) {
            if (box.isSelected()) {
                participants.add(box.getActionCommand());
            }
        }
        final String payer = (String) this.payerBox.getSelectedItem();
        final String groupId = this.addExpenseViewModel.getState().getGroupId();
        final String currency = (String) this.currencyBox.getSelectedItem();

        if (this.editingExpenseId != null) {
            this.editExpenseController.execute(this.editingExpenseId, this.descriptionField.getText(),
                    this.amountField.getText(), currency, payer, participants);
        }
        else {
            this.addExpenseController.execute(groupId, this.descriptionField.getText(), this.amountField.getText(),
                    currency, payer, participants);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final AddExpenseState state = (AddExpenseState) evt.getNewValue();

        if (!state.getMemberEmails().equals(this.shownMembers) || !state.getMemberNames().equals(this.memberNames)) {
            this.memberNames = state.getMemberNames();
            showMembers(state.getMemberEmails());
        }

        // A different group was opened: start the currency on that group's currency
        if (!state.getBaseCurrency().equals(this.baseCurrency)) {
            this.baseCurrency = state.getBaseCurrency();
            this.currencyBox.setSelectedItem(this.baseCurrency);
        }

        this.expenseListModel.clear();
        for (String row : state.getExpenseRows()) {
            this.expenseListModel.addElement(row);
        }
        this.emptyExpenses.setVisible(this.expenseListModel.isEmpty());

        if (state.getErrorMessage() != null) {
            this.messageLabel.setForeground(Theme.ERROR);
            this.messageLabel.setText(state.getErrorMessage());
        }
        else if (state.getSuccessMessage() != null) {
            this.messageLabel.setForeground(SUCCESS);
            this.messageLabel.setText(state.getSuccessMessage());
            this.descriptionField.setText("");
            this.amountField.setText("");
            this.currencyBox.setSelectedItem(this.baseCurrency);
            stopEditing();
        }
    }

    private void showMembers(List<String> memberEmails) {
        this.shownMembers = memberEmails;
        this.payerBox.removeAllItems();
        this.participantsPanel.removeAll();
        this.participantBoxes.clear();
        for (String email : memberEmails) {
            this.payerBox.addItem(email);
            final JCheckBox box = new JCheckBox(nameFor(email), true);
            box.setActionCommand(email);
            box.setToolTipText(email);
            box.setFont(Theme.font(Font.PLAIN, 13f));
            box.setForeground(Theme.INK);
            box.setOpaque(false);
            this.participantBoxes.add(box);
            this.participantsPanel.add(box);
        }
        this.participantsPanel.revalidate();
        this.participantsPanel.repaint();
    }
}
