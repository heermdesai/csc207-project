package use_case.view_members;

/**
 * What the controller calls. The interactor implements this.
 */
public interface ViewMembersInputBoundary {
    /**
     * Runs the View Members use case.
     * @param inputData what the user entered
     */
    void execute(ViewMembersInputData inputData);
}
