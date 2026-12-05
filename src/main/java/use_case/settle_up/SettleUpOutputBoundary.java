package use_case.settle_up;

/**
 * The Output Boundary for the Settle Up use cases (suggesting and recording payments).
 */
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
