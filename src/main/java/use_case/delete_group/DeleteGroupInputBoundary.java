package use_case.delete_group;

/**
 * What the controller calls. The interactor implements this.
 */
public interface DeleteGroupInputBoundary {
    /**
     * Runs the Delete Group use case.
     * @param inputData what the user entered
     */
    void execute(DeleteGroupInputData inputData);
}
