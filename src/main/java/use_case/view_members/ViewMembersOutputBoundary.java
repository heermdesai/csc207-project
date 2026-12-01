package use_case.view_members;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface ViewMembersOutputBoundary {
    void prepareSuccessView(ViewMembersOutputData outputData);

    void prepareFailView(String errorMessage);
}
