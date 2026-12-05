package use_case.settle_up;

/**
 * The Input Boundary for suggesting the fewest payments that settle a group.
 */
public interface SuggestTransfersInputBoundary {

    /**
     * Runs the Suggest Transfers use case.
     * @param inputData what the user entered
     */
    void execute(SuggestTransfersInputData inputData);
}
