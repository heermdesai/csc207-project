package interface_adapter.signup;

/**
 * The state for the Signup View Model.
 */
public class SignupState {
    private String name = "";
    private String email = "";
    private String emailError;
    private String password = "";
    private String passwordError;
    private String repeatPassword = "";
    private String repeatPasswordError;

    /**
     * Returns the name.
     * @return the name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Sets the name.
     * @param name the new name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Returns the email error.
     * @return the email error
     */
    public String getEmailError() {
        return this.emailError;
    }

    /**
     * Returns the password.
     * @return the password
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * Returns the password error.
     * @return the password error
     */
    public String getPasswordError() {
        return this.passwordError;
    }

    /**
     * Returns the repeat password.
     * @return the repeat password
     */
    public String getRepeatPassword() {
        return this.repeatPassword;
    }

    /**
     * Returns the repeat password error.
     * @return the repeat password error
     */
    public String getRepeatPasswordError() {
        return this.repeatPasswordError;
    }

    /**
     * Sets the email.
     * @param email the new email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Sets the email error.
     * @param emailError the new email error
     */
    public void setEmailError(String emailError) {
        this.emailError = emailError;
    }

    /**
     * Sets the password.
     * @param password the new password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Sets the password error.
     * @param passwordError the new password error
     */
    public void setPasswordError(String passwordError) {
        this.passwordError = passwordError;
    }

    /**
     * Sets the repeat password.
     * @param repeatPassword the new repeat password
     */
    public void setRepeatPassword(String repeatPassword) {
        this.repeatPassword = repeatPassword;
    }

    /**
     * Sets the repeat password error.
     * @param repeatPasswordError the new repeat password error
     */
    public void setRepeatPasswordError(String repeatPasswordError) {
        this.repeatPasswordError = repeatPasswordError;
    }

    @Override
    public String toString() {
        return "SignupState{"
                + "name='" + this.name + '\''
                + ", email='" + this.email + '\''
                + ", password='" + this.password + '\''
                + ", repeatPassword='" + this.repeatPassword + '\''
                + '}';
    }
}
