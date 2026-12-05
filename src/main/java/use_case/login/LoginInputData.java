package use_case.login;

/**
 * The Input Data for the Login Use Case.
 */
public class LoginInputData {

    private final String email;
    private final String password;

    /**
     * Creates a new login input data.
     * @param email the email
     * @param password the password
     */
    public LoginInputData(String email, String password) {
        this.email = email;
        this.password = password;
    }

    String getEmail() {
        return this.email;
    }

    String getPassword() {
        return this.password;
    }

}
