package use_case.login;

/**
 * Output Data for the Login Use Case.
 */
public class LoginOutputData {

    private final String email;
    private final String name;
    private final boolean useCaseFailed;

    /**
     * Creates a new login output data.
     * @param email the email
     * @param name the name
     * @param useCaseFailed the use case failed
     */
    public LoginOutputData(String email, String name, boolean useCaseFailed) {
        this.email = email;
        this.name = name;
        this.useCaseFailed = useCaseFailed;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Returns the name.
     * @return the name
     */
    public String getName() {
        return this.name;
    }

}
