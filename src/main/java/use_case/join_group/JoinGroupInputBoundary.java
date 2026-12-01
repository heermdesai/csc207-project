package use_case.join_group;

/**
 * What the controller calls. The interactor implements this.
 */
public interface JoinGroupInputBoundary {
    void execute(JoinGroupInputData inputData);
}