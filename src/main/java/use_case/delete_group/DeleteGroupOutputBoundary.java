package use_case.delete_group;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface DeleteGroupOutputBoundary {
    void prepareSuccessView(DeleteGroupOutputData outputData);

    void prepareFailView(String errorMessage);
}
