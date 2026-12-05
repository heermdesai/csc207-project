package use_case.settle_up;

/**
 * The Input Boundary for recording that a suggested payment was made.
 */
public interface RecordSettlementInputBoundary {

    /**
     * Runs the Record Settlement use case.
     * @param inputData what the user entered
     */
    void execute(RecordSettlementInputData inputData);
}
