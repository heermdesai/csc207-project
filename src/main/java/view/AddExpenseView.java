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
    private final SecondaryButton cancelEditButton = new SecondaryButton("Cancel edit", Theme.INK, Theme.BORDER, Theme.CANVAS);

    private final JTextField descriptionField = new JTextField();
    private final JTextField amountField = new JTextField();
    private final JComboBox<String> currencyBox = new JComboBox<>(CURRENCIES);
    private String baseCurrency = "";
    private final JComboBox<String> payerBox = new JComboBox<>();
    private final JPanel participantsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    private final List<JCheckBox> participantBoxes = new ArrayList<>();
    private final JLabel messageLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final DefaultListModel<String> expenseListModel = new DefaultListModel<>();
    private final JList<String> expenseList = new JList<>(expenseListModel);
    private final JLabel emptyExpenses = AuthLayout.text("No expenses yet.", Font.PLAIN, 13f, Theme.MUTED);

    private List<String> shownMembers = new ArrayList<>();
    private Map<String, String> memberNames = new LinkedHashMap<>();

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
        addButton.addActionListener(event -> submit());
        cancelEditButton.addActionListener(event -> cancelEdit());
        cancelEditButton.setVisible(false);
        amountField.addActionListener(event -> submit());

        currencyBox.setFont(Theme.font(Font.PLAIN, 14f));
        currencyBox.setAlignmentX(LEFT_ALIGNMENT);
        currencyBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));

        payerBox.setFont(Theme.font(Font.PLAIN, 14f));
        payerBox.setAlignmentX(LEFT_ALIGNMENT);
        payerBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
        final ListCellRenderer<? super String> defaultPayerRenderer = payerBox.getRenderer();
        payerBox.setRenderer((list, email, index, selected, focused) -> defaultPayerRenderer
                .getListCellRendererComponent(list, nameFor(email), index, selected, focused));
        participantsPanel.setOpaque(false);
        participantsPanel.setAlignmentX(LEFT_ALIGNMENT);

        final JPanel form = AuthLayout.formColumn();
        form.add(AuthLayout.heading("Add expense", "Split equally between the people involved."));
        form.add(Box.createVerticalStrut(20));
        form.add(AuthLayout.field("Description", new InputField(descriptionField), null));
        form.add(Box.createVerticalStrut(14));
        form.add(AuthLayout.field("Amount", new InputField(amountField), null));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Currency", currencyBox));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Paid by", payerBox));
        form.add(Box.createVerticalStrut(14));
        form.add(labelled("Split between", participantsPanel));
        form.add(Box.createVerticalStrut(14));
        form.add(messageLabel);
        form.add(Box.createVerticalStrut(12));
        form.add(addButton);
        form.add(Box.createVerticalStrut(8));
        form.add(cancelEditButton);

        final RoundedPanel card = new RoundedPanel(new BorderLayout(), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        card.add(form, BorderLayout.NORTH);
        card.setPreferredSize(new Dimension(FORM_WIDTH + 48, 0));
        return card;
    }

    private JPanel expensesCard() {
        final JList<String> list = expenseList;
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
        body.add(emptyExpenses, BorderLayout.NORTH);
        body.add(scroll, BorderLayout.CENTER);

        final RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        card.add(AuthLayout.text("Expenses", Font.BOLD, 16f, Theme.INK), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        final SecondaryButton deleteButton = new SecondaryButton("Delete selected", Theme.ERROR, Theme.BORDER, Theme.CANVAS);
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
            final String text = split < 0 ? escape(value)
                    : "<b>" + escape(value.substring(0, split)) + "</b><br>" + escape(value.substring(split + 2));
            final JLabel row = new JLabel("<html><body style='width:" + width + "px'>" + text + "</body></html>");
            row.setFont(Theme.font(Font.PLAIN, 13f));
            row.setForeground(Theme.INK);
            if (selected) {
                row.setOpaque(true);
                row.setBackground(Theme.CANVAS);
            }
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(index == 0 ? 0 : 1, 0, 0, 0, Theme.BORDER),
                    BorderFactory.createEmptyBorder(ROW_PADDING, 0, ROW_PADDING, 0)));
            return row;
        };
    }

    private String nameFor(String email) {
        if (email == null) {
            return null;
        }
        final String name = memberNames.get(email);
        return name == null || name.isBlank() ? email : name;
    }

    private String withNames(String text) {
        String result = text;
        final List<String> emails = new ArrayList<>(memberNames.keySet());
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

    public void setAddExpenseController(AddExpenseController addExpenseController) {
        this.addExpenseController = addExpenseController;
    }

    public void setDeleteExpenseController(DeleteExpenseController deleteExpenseController) {
        this.deleteExpenseController = deleteExpenseController;
    }

    public void setEditExpenseController(EditExpenseController editExpenseController) {
        this.editExpenseController = editExpenseController;
    }

    /** Runs when "Edit selected" is clicked: fills the form with that expense's values. */
    private void editSelected() {
        final int row = expenseList.getSelectedIndex();
        if (row == -1) {
            messageLabel.setForeground(Theme.ERROR);
            messageLabel.setText("Select an expense to edit.");
            return;
        }
        final AddExpenseState state = addExpenseViewModel.getState();
        final ExpenseFormValues values = state.getExpenseValues().get(row);

        descriptionField.setText(values.getDescription());
        amountField.setText(values.getAmount());
        currencyBox.setSelectedItem(values.getCurrency());
        payerBox.setSelectedItem(values.getPayerEmail());
        for (JCheckBox box : participantBoxes) {
            box.setSelected(values.getParticipantEmails().contains(box.getActionCommand()));
        }

        editingExpenseId = state.getExpenseIds().get(row);
        addButton.setText("Save changes");
        cancelEditButton.setVisible(true);
        messageLabel.setForeground(Theme.MUTED);
        messageLabel.setText("Editing " + values.getDescription() + ". Change it, then click Save changes.");
    }

    /** Runs when "Cancel edit" is clicked: back to adding, nothing changed. */
    private void cancelEdit() {
        stopEditing();
        descriptionField.setText("");
        amountField.setText("");
        currencyBox.setSelectedItem(baseCurrency);
        messageLabel.setText(" ");
    }

    private void stopEditing() {
        editingExpenseId = null;
        addButton.setText("Add expense");
        cancelEditButton.setVisible(false);
    }

    /** Runs when "Delete selected" is clicked. */
    private void deleteSelected() {
        final int row = expenseList.getSelectedIndex();
        if (row == -1) {
            messageLabel.setForeground(Theme.ERROR);
            messageLabel.setText("Select an expense to delete.");
            return;
        }
        final int answer = JOptionPane.showConfirmDialog(this, "Delete this expense?",
                "Delete expense", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            final String expenseId = addExpenseViewModel.getState().getExpenseIds().get(row);
            deleteExpenseController.execute(expenseId);
        }
    }

    private void submit() {
        final List<String> participants = new ArrayList<>();
        for (JCheckBox box : participantBoxes) {
            if (box.isSelected()) {
                participants.add(box.getActionCommand());
            }
        }
        final String payer = (String) payerBox.getSelectedItem();
        final String groupId = addExpenseViewModel.getState().getGroupId();
        final String currency = (String) currencyBox.getSelectedItem();

        if (editingExpenseId != null) {
            editExpenseController.execute(editingExpenseId, descriptionField.getText(),
                    amountField.getText(), currency, payer, participants);
        }
        else {
            addExpenseController.execute(groupId, descriptionField.getText(), amountField.getText(),
                    currency, payer, participants);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final AddExpenseState state = (AddExpenseState) evt.getNewValue();

        if (!state.getMemberEmails().equals(shownMembers) || !state.getMemberNames().equals(memberNames)) {
            memberNames = state.getMemberNames();
            showMembers(state.getMemberEmails());
        }

        // A different group was opened: start the currency on that group's currency
        if (!state.getBaseCurrency().equals(baseCurrency)) {
            baseCurrency = state.getBaseCurrency();
            currencyBox.setSelectedItem(baseCurrency);
        }

        expenseListModel.clear();
        for (String row : state.getExpenseRows()) {
            expenseListModel.addElement(row);
        }
        emptyExpenses.setVisible(expenseListModel.isEmpty());

        if (state.getErrorMessage() != null) {
            messageLabel.setForeground(Theme.ERROR);
            messageLabel.setText(state.getErrorMessage());
        }
        else if (state.getSuccessMessage() != null) {
            messageLabel.setForeground(SUCCESS);
            messageLabel.setText(state.getSuccessMessage());
            descriptionField.setText("");
            amountField.setText("");
            currencyBox.setSelectedItem(baseCurrency);
            stopEditing();
        }
    }

    private void showMembers(List<String> memberEmails) {
        shownMembers = memberEmails;
        payerBox.removeAllItems();
        participantsPanel.removeAll();
        participantBoxes.clear();
        for (String email : memberEmails) {
            payerBox.addItem(email);
            final JCheckBox box = new JCheckBox(nameFor(email), true);
            box.setActionCommand(email);
            box.setToolTipText(email);
            box.setFont(Theme.font(Font.PLAIN, 13f));
            box.setForeground(Theme.INK);
            box.setOpaque(false);
            participantBoxes.add(box);
            participantsPanel.add(box);
        }
        participantsPanel.revalidate();
        participantsPanel.repaint();
    }
}
