package use_case.view_members;

/**
 * What the controller calls. The interactor implements this.
 */
public interface ViewMembersInputBoundary {
    void execute(ViewMembersInputData inputData);
}
