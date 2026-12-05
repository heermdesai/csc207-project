package interface_adapter.login;

/**
 * The state for the Login View Model.
 */
public class LoginState {
    private String email = "";
    private String loginError;
    private String password = "";

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Returns the login error.
     * @return the login error
     */
    public String getLoginError() {
        return this.loginError;
    }

    /**
     * Returns the password.
     * @return the password
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * Sets the email.
     * @param email the new email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Sets the login error.
     * @param emailError the new email error
     */
    public void setLoginError(String emailError) {
        this.loginError = emailError;
    }

    /**
     * Sets the password.
     * @param password the new password
     */
    public void setPassword(String password) {
        this.password = password;
    }

}
