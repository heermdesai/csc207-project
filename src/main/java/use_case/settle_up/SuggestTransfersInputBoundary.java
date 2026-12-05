package use_case.settle_up;

public interface SuggestTransfersInputBoundary {

    /**
     * Runs the Suggest Transfers use case.
     * @param inputData what the user entered
     */
    void execute(SuggestTransfersInputData inputData);
}
