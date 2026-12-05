package use_case.join_group;

/**
 * What the controller calls. The interactor implements this.
 */
public interface JoinGroupInputBoundary {
    /**
     * Runs the Join Group use case.
     * @param inputData what the user entered
     */
    void execute(JoinGroupInputData inputData);
}