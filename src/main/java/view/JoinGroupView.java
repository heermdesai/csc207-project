package view;

import interface_adapter.join_group.JoinGroupController;
import interface_adapter.join_group.JoinGroupState;
import interface_adapter.join_group.JoinGroupViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The form for joining a group with a join code.
 */
public class JoinGroupView extends JPanel implements PropertyChangeListener {

    private static final int WIDTH = 420;

    private final JoinGroupViewModel joinGroupViewModel;
    private final JTextField codeField = new JTextField();
    private final JLabel errorLabel = AuthLayout.errorLabel();
    private final JPanel successBox;
    private final JLabel successTitle = AuthLayout.text(" ", Font.BOLD, 16f, Theme.INK);
    private final PrimaryButton joinButton = new PrimaryButton("Join group");
    private JoinGroupController joinGroupController;
    private String email = "";

    /**
     * Creates a new join group view.
     * @param joinGroupViewModel the view model for join group
     */
    public JoinGroupView(JoinGroupViewModel joinGroupViewModel) {
        this.joinGroupViewModel = joinGroupViewModel;
        joinGroupViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        this.joinButton.addActionListener(evt -> submit());
        this.codeField.addActionListener(evt -> submit());

        this.successBox = success();
        this.successBox.setVisible(false);

        final JPanel form = AuthLayout.formColumn();
        form.add(AuthLayout.heading("Join a group", "Enter the code a friend shared with you."));
        form.add(Box.createVerticalStrut(22));
        form.add(AuthLayout.field("Join code", new InputField(this.codeField),
                AuthLayout.hint("6 letters and numbers, like K7X2QP.")));
        form.add(Box.createVerticalStrut(14));
        form.add(this.errorLabel);
        form.add(Box.createVerticalStrut(14));
        form.add(this.joinButton);
        form.add(Box.createVerticalStrut(18));
        form.add(this.successBox);
        add(form, BorderLayout.NORTH);
        setPreferredSize(new Dimension(WIDTH + 64, 400));
    }

    private JPanel success() {
        final RoundedPanel box = new RoundedPanel(new BorderLayout(12, 6), 24, Theme.LIME_SOFT, null);
        box.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        box.add(this.successTitle, BorderLayout.CENTER);
        final SecondaryButton done = new SecondaryButton("Done", Theme.INK, Theme.INK, Theme.LIME);
        done.setPreferredSize(new Dimension(90, 34));
        done.addActionListener(evt -> close());
        box.add(done, BorderLayout.EAST);
        box.setAlignmentX(LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        return box;
    }

    private void submit() {
        if (this.joinButton.isEnabled()) {
            setFormEnabled(false);
            AuthLayout.showError(this.errorLabel, null);
            this.joinGroupController.execute(this.codeField.getText(), this.email);
        }
    }

    /** Clears the form and remembers who is joining. Called each time the dialog opens. */
    public void prepare(String userEmail) {
        this.email = userEmail;
        this.codeField.setText("");
        AuthLayout.showError(this.errorLabel, null);
        this.successBox.setVisible(false);
        setFormEnabled(true);
    }

    private void setFormEnabled(boolean enabled) {
        this.joinButton.setEnabled(enabled);
        this.codeField.setEnabled(enabled);
    }

    private void close() {
        final Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final JoinGroupState state = this.joinGroupViewModel.getState();
        AuthLayout.showError(this.errorLabel, state.getErrorMessage());
        final boolean joined = state.getErrorMessage() == null && !state.getSuccessMessage().isEmpty();
        if (joined) {
            this.successTitle.setText(state.getSuccessMessage());
        }
        this.successBox.setVisible(joined);
        setFormEnabled(!joined);
        revalidate();
        repaint();
    }

    /**
     * Returns the view name.
     * @return the view name
     */
    public String getViewName() {
        return this.joinGroupViewModel.getViewName();
    }

    /**
     * Sets the join group controller.
     * @param joinGroupController the new join group controller
     */
    public void setJoinGroupController(JoinGroupController joinGroupController) {
        this.joinGroupController = joinGroupController;
    }
}
