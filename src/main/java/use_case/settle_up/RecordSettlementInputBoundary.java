package use_case.settle_up;

public interface RecordSettlementInputBoundary {

    /**
     * Runs the Record Settlement use case.
     * @param inputData what the user entered
     */
    void execute(RecordSettlementInputData inputData);
}
