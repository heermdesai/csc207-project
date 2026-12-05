package view;

import interface_adapter.create_group.CreateGroupController;
import interface_adapter.create_group.CreateGroupState;
import interface_adapter.create_group.CreateGroupViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The form for creating a new group.
 */
public class CreateGroupView extends JPanel implements PropertyChangeListener {

    private static final String[] CURRENCIES = {"CAD", "USD", "EUR", "GBP", "INR"};
    private static final int WIDTH = 420;
    private static final int FIELD_HEIGHT = 44;

    private final CreateGroupViewModel createGroupViewModel;
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> currencyBox = new JComboBox<>(CURRENCIES);
    private final JLabel errorLabel = AuthLayout.errorLabel();
    private final JPanel successBox;
    private final JLabel joinCodeLabel = AuthLayout.text(" ", Font.BOLD, 26f, Theme.INK);
    private final JLabel successTitle = AuthLayout.text(" ", Font.BOLD, 14f, Theme.INK);
    private final PrimaryButton createButton = new PrimaryButton("Create group");
    private CreateGroupController createGroupController;
    private String creatorEmail = "";

    /**
     * Creates a new create group view.
     * @param createGroupViewModel the view model for create group
     */
    public CreateGroupView(CreateGroupViewModel createGroupViewModel) {
        this.createGroupViewModel = createGroupViewModel;
        createGroupViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        this.currencyBox.setFont(Theme.font(Font.PLAIN, 14f));
        this.currencyBox.setAlignmentX(LEFT_ALIGNMENT);
        this.currencyBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));

        this.createButton.addActionListener(evt -> submit());
        this.nameField.addActionListener(evt -> submit());

        this.successBox = success();
        this.successBox.setVisible(false);

        final JPanel form = AuthLayout.formColumn();
        form.add(AuthLayout.heading("New group", "You'll get a join code to share with friends."));
        form.add(Box.createVerticalStrut(22));
        form.add(AuthLayout.field("Group name", new InputField(this.nameField), null));
        form.add(Box.createVerticalStrut(16));
        form.add(labelled("Currency", this.currencyBox,
                AuthLayout.hint("All balances in this group are kept in this currency.")));
        form.add(Box.createVerticalStrut(14));
        form.add(this.errorLabel);
        form.add(Box.createVerticalStrut(14));
        form.add(this.createButton);
        form.add(Box.createVerticalStrut(18));
        form.add(this.successBox);
        add(form, BorderLayout.NORTH);
        setPreferredSize(new Dimension(WIDTH + 64, 470));
    }

    private static JPanel labelled(String label, JComponent input, JLabel hint) {
        final JPanel panel = AuthLayout.formColumn();
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(AuthLayout.text(label, Font.BOLD, 13f, Theme.INK));
        panel.add(Box.createVerticalStrut(8));
        panel.add(input);
        panel.add(Box.createVerticalStrut(6));
        panel.add(hint);
        return panel;
    }

    private JPanel success() {
        final RoundedPanel box = new RoundedPanel(new BorderLayout(0, 6), 24, Theme.LIME_SOFT, null);
        box.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        box.add(this.successTitle, BorderLayout.NORTH);
        final JPanel codeRow = new JPanel(new BorderLayout(12, 0));
        codeRow.setOpaque(false);
        codeRow.add(this.joinCodeLabel, BorderLayout.CENTER);
        final JPanel copyHolder = new JPanel(new GridBagLayout());
        copyHolder.setOpaque(false);
        copyHolder.add(new CopyButton("Copy", 90, 30, this.joinCodeLabel::getText));
        codeRow.add(copyHolder, BorderLayout.EAST);
        box.add(codeRow, BorderLayout.CENTER);
        final SecondaryButton done = new SecondaryButton("Done", Theme.INK, Theme.INK, Theme.LIME);
        done.addActionListener(evt -> close());
        final JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(AuthLayout.text("Share this code so friends can join.", Font.PLAIN, 12f, Theme.MUTED),
                BorderLayout.CENTER);
        done.setPreferredSize(new Dimension(90, 34));
        footer.add(done, BorderLayout.EAST);
        box.add(footer, BorderLayout.SOUTH);
        box.setAlignmentX(LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        return box;
    }

    private void submit() {
        if (this.createButton.isEnabled()) {
            setFormEnabled(false);
            AuthLayout.showError(this.errorLabel, null);
            this.createGroupController.execute(this.nameField.getText(), this.creatorEmail,
                    (String) this.currencyBox.getSelectedItem());
        }
    }

    /**
     * Prepares.
     * @param email the email
     */
    public void prepare(String email) {
        this.creatorEmail = email;
        this.nameField.setText("");
        this.currencyBox.setSelectedIndex(0);
        AuthLayout.showError(this.errorLabel, null);
        this.successBox.setVisible(false);
        setFormEnabled(true);
    }

    private void setFormEnabled(boolean enabled) {
        this.createButton.setEnabled(enabled);
        this.nameField.setEnabled(enabled);
        this.currencyBox.setEnabled(enabled);
    }

    private void close() {
        final Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final CreateGroupState state = this.createGroupViewModel.getState();
        AuthLayout.showError(this.errorLabel, state.getErrorMessage());
        final boolean created = state.getErrorMessage() == null && !state.getJoinCode().isEmpty();
        if (created) {
            this.successTitle.setText("\u201c" + state.getGroupName() + "\u201d is ready");
            this.joinCodeLabel.setText(state.getJoinCode());
        }
        this.successBox.setVisible(created);
        setFormEnabled(!created);
        revalidate();
        repaint();
    }

    /**
     * Returns the view name.
     * @return the view name
     */
    public String getViewName() {
        return this.createGroupViewModel.getViewName();
    }

    /**
     * Sets the create group controller.
     * @param createGroupController the new create group controller
     */
    public void setCreateGroupController(CreateGroupController createGroupController) {
        this.createGroupController = createGroupController;
    }
}
