package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;

import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View for the Signup Use Case.
 */
public class SignupView extends JPanel implements PropertyChangeListener {

    private final String viewName = "sign up";

    private final SignupViewModel signupViewModel;
    private final JTextField nameInputField = new JTextField();
    private final JTextField emailInputField = new JTextField();
    private final JPasswordField passwordInputField = new JPasswordField();
    private final JPasswordField repeatPasswordInputField = new JPasswordField();
    private final JLabel errorLabel = AuthLayout.errorLabel();
    private SignupController signupController;

    /**
     * Creates a new signup view.
     * @param signupViewModel the view model for signup
     */
    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        signupViewModel.addPropertyChangeListener(this);

        final PrimaryButton createAccount = new PrimaryButton("Create account");
        createAccount.addActionListener(evt -> submit());
        this.repeatPasswordInputField.addActionListener(evt -> submit());

        final JPanel form = AuthLayout.formColumn();
        form.add(AuthLayout.tabs(false, () -> this.signupController.switchToLoginView(), () -> { }));
        form.add(Box.createVerticalStrut(28));
        form.add(AuthLayout.heading("Create your account", "Use your email. Takes 20 seconds."));
        form.add(Box.createVerticalStrut(24));
        form.add(AuthLayout.field("Name", new InputField(this.nameInputField), null));
        form.add(Box.createVerticalStrut(18));
        form.add(AuthLayout.field("Email", new InputField(this.emailInputField), null));
        form.add(Box.createVerticalStrut(18));
        form.add(AuthLayout.field("Password", new InputField(this.passwordInputField),
                AuthLayout.hint("At least 8 characters")));
        form.add(Box.createVerticalStrut(18));
        form.add(AuthLayout.field("Confirm password", new InputField(this.repeatPasswordInputField),
                AuthLayout.hint("Must match the password above")));
        form.add(Box.createVerticalStrut(14));
        form.add(this.errorLabel);
        form.add(Box.createVerticalStrut(14));
        form.add(createAccount);
        form.add(Box.createVerticalStrut(20));
        form.add(AuthLayout.note("Got an invite code? You can join the group right after signing up."));

        AuthLayout.build(this, form);
        addListeners();
    }

    private void addListeners() {
        this.nameInputField.getDocument().addDocumentListener(new TextChangeListener(() -> {
            final SignupState state = this.signupViewModel.getState();
            state.setName(this.nameInputField.getText());
            this.signupViewModel.setState(state);
        }));
        this.emailInputField.getDocument().addDocumentListener(new TextChangeListener(() -> {
            final SignupState state = this.signupViewModel.getState();
            state.setEmail(this.emailInputField.getText().trim());
            this.signupViewModel.setState(state);
        }));
        this.passwordInputField.getDocument().addDocumentListener(new TextChangeListener(() -> {
            final SignupState state = this.signupViewModel.getState();
            state.setPassword(new String(this.passwordInputField.getPassword()));
            this.signupViewModel.setState(state);
        }));
        this.repeatPasswordInputField.getDocument().addDocumentListener(new TextChangeListener(() -> {
            final SignupState state = this.signupViewModel.getState();
            state.setRepeatPassword(new String(this.repeatPasswordInputField.getPassword()));
            this.signupViewModel.setState(state);
        }));
    }

    private void submit() {
        final SignupState state = this.signupViewModel.getState();
        AuthLayout.showError(this.errorLabel, null);
        this.signupController.execute(state.getName(), state.getEmail(), state.getPassword(),
                state.getRepeatPassword());
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final SignupState state = (SignupState) evt.getNewValue();
        AuthLayout.showError(this.errorLabel, state.getEmailError());
    }

    /**
     * Returns the view name.
     * @return the view name
     */
    public String getViewName() {
        return this.viewName;
    }

    /**
     * Sets the signup controller.
     * @param controller the new controller
     */
    public void setSignupController(SignupController controller) {
        this.signupController = controller;
    }
}
