package interface_adapter.settle_up;

import use_case.settle_up.RecordSettlementInputBoundary;
import use_case.settle_up.RecordSettlementInputData;
import use_case.settle_up.SuggestTransfersInputBoundary;
import use_case.settle_up.SuggestTransfersInputData;

/**
 * Sends Settle Up screen actions to the use cases.
 */
public class SettleUpController {

    private final SuggestTransfersInputBoundary suggestTransfers;
    private final RecordSettlementInputBoundary recordSettlement;

    /**
     * Creates a new settle up controller.
     * @param suggestTransfers the suggest transfers
     * @param recordSettlement the record settlement
     */
    public SettleUpController(SuggestTransfersInputBoundary suggestTransfers,
                              RecordSettlementInputBoundary recordSettlement) {
        this.suggestTransfers = suggestTransfers;
        this.recordSettlement = recordSettlement;
    }

    /**
     * Suggests the transfers.
     * @param groupId the group id
     */
    public void suggestTransfers(String groupId) {
        this.suggestTransfers.execute(new SuggestTransfersInputData(groupId));
    }

    /**
     * Records the settlement.
     * @param groupId the group id
     * @param fromEmail the from email
     * @param toEmail the to email
     * @param amount the amount
     */
    public void recordSettlement(String groupId, String fromEmail, String toEmail, String amount) {
        final RecordSettlementInputData inputData = new RecordSettlementInputData(
                groupId, fromEmail, toEmail, amount);
        this.recordSettlement.execute(inputData);
    }
}
