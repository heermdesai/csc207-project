package use_case.join_group;

/**
 * What the interactor calls when it's done. The presenter implements this.
 */
public interface JoinGroupOutputBoundary {
    void prepareSuccessView(JoinGroupOutputData outputData);

    void prepareFailView(String errorMessage);
}