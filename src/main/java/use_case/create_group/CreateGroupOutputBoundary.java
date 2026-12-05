package use_case.create_group;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface CreateGroupOutputBoundary {
    /**
     * Shows the result of a successful Create Group.
     * @param outputData the result to show
     */
    void prepareSuccessView(CreateGroupOutputData outputData);

    /**
     * Shows why Create Group failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
