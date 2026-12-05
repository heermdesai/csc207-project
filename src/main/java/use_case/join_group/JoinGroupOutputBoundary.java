package use_case.join_group;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface JoinGroupOutputBoundary {
    /**
     * Shows the result of a successful Join Group.
     * @param outputData the result to show
     */
    void prepareSuccessView(JoinGroupOutputData outputData);

    /**
     * Shows why Join Group failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}