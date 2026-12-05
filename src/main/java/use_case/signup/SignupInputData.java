package use_case.signup;

/**
 * The Input Data for the Signup Use Case.
 */
public class SignupInputData {

    private final String name;
    private final String email;
    private final String password;
    private final String repeatPassword;

    /**
     * Creates a new signup input data.
     * @param name the name
     * @param email the email
     * @param password the password
     * @param repeatPassword the repeat password
     */
    public SignupInputData(String name, String email, String password, String repeatPassword) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.repeatPassword = repeatPassword;
    }

    String getName() {
        return this.name;
    }

    String getEmail() {
        return this.email;
    }

    String getPassword() {
        return this.password;
    }

    /**
     * Returns the repeat password.
     * @return the repeat password
     */
    public String getRepeatPassword() {
        return this.repeatPassword;
    }
}
