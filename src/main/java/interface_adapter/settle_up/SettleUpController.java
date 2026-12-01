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

    public SettleUpController(SuggestTransfersInputBoundary suggestTransfers,
                              RecordSettlementInputBoundary recordSettlement) {
        this.suggestTransfers = suggestTransfers;
        this.recordSettlement = recordSettlement;
    }

    public void suggestTransfers(String groupId) {
        suggestTransfers.execute(new SuggestTransfersInputData(groupId));
    }

    public void recordSettlement(String groupId, String fromEmail, String toEmail, String amount) {
        RecordSettlementInputData inputData = new RecordSettlementInputData(
                groupId, fromEmail, toEmail, amount);
        recordSettlement.execute(inputData);
    }
}
