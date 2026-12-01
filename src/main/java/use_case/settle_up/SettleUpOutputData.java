package use_case.settle_up;

import entity.SuggestedTransfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suggested payments to show on the Settle Up screen.
 */
public class SettleUpOutputData {

    private final List<SuggestedTransfer> transfers;
    private final String currencyCode;

    public SettleUpOutputData(List<SuggestedTransfer> transfers, String currencyCode) {
        this.transfers = Collections.unmodifiableList(new ArrayList<>(transfers));
        this.currencyCode = currencyCode;
    }

    public List<SuggestedTransfer> getTransfers() {
        return transfers;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public boolean isNothingToSettle() {
        return transfers.isEmpty();
    }
}
