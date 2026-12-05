package use_case.delete_group;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface DeleteGroupOutputBoundary {
    /**
     * Shows the result of a successful Delete Group.
     * @param outputData the result to show
     */
    void prepareSuccessView(DeleteGroupOutputData outputData);

    /**
     * Shows why Delete Group failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
