package use_case.view_members;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface ViewMembersOutputBoundary {
    /**
     * Shows the result of a successful View Members.
     * @param outputData the result to show
     */
    void prepareSuccessView(ViewMembersOutputData outputData);

    /**
     * Shows why View Members failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
