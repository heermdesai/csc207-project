package use_case.create_group;

/**
 * What the controller calls. The interactor implements this.
 */
public interface CreateGroupInputBoundary {
    /**
     * Runs the Create Group use case.
     * @param inputData what the user entered
     */
    void execute(CreateGroupInputData inputData);
}