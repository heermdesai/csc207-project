package use_case.logout;

/**
 * The Output Boundary for the Logout use case.
 */
public interface LogoutOutputBoundary {

    /**
     * Shows the result of a successful Logout.
     * @param outputData the result to show
     */
    void prepareSuccessView(LogoutOutputData outputData);

    /**
     * Shows why Logout failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
