package use_case.logout;

public class LogoutOutputData {

    private final String email;

    /**
     * Creates a new logout output data.
     * @param email the email
     */
    public LogoutOutputData(String email) {
        this.email = email;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }
}
