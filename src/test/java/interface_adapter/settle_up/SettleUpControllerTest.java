package interface_adapter.settle_up;

import org.junit.jupiter.api.Test;
import use_case.settle_up.RecordSettlementInputData;
import use_case.settle_up.SuggestTransfersInputData;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettleUpControllerTest {

    @Test
    void sendsScreenActionsToTheCorrectUseCases() {
        final SuggestTransfersInputData[] suggestionInput = new SuggestTransfersInputData[1];
        final RecordSettlementInputData[] settlementInput = new RecordSettlementInputData[1];
        final SettleUpController controller = new SettleUpController(
                input -> suggestionInput[0] = input,
                input -> settlementInput[0] = input);

        controller.suggestTransfers("g1");
        controller.recordSettlement("g1", "bob@mail.com", "alice@mail.com",
                new BigDecimal("12.50").toPlainString());

        assertEquals("g1", suggestionInput[0].getGroupId());
        assertEquals("g1", settlementInput[0].getGroupId());
        assertEquals("bob@mail.com", settlementInput[0].getFromEmail());
        assertEquals("alice@mail.com", settlementInput[0].getToEmail());
        assertEquals("12.50", settlementInput[0].getAmount());
    }
}
