package use_case.settle_up;

public interface SettleUpOutputBoundary {

    void prepareSuccessView(SettleUpOutputData outputData);

    void prepareFailView(String errorMessage);
}
