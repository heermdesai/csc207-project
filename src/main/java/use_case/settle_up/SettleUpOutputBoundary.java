package use_case.settle_up;

public interface SettleUpOutputBoundary {

    /**
     * Shows the result of a successful Settle Up.
     * @param outputData the result to show
     */
    void prepareSuccessView(SettleUpOutputData outputData);

    /**
     * Shows why Settle Up failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
