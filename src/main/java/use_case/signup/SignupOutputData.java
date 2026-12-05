package use_case.signup;

/**
 * Output Data for the Signup Use Case.
 */
public class SignupOutputData {

    private final String email;

    private final boolean useCaseFailed;

    /**
     * Creates a new signup output data.
     * @param email the email
     * @param useCaseFailed the use case failed
     */
    public SignupOutputData(String email, boolean useCaseFailed) {
        this.email = email;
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
     * Returns whether this signup output data is use case failed.
     * @return true if use case failed, false otherwise
     */
    public boolean isUseCaseFailed() {
        return this.useCaseFailed;
    }
}
