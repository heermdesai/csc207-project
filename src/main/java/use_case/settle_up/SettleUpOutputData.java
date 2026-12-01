package use_case.settle_up;

import entity.SuggestedTransfer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Suggested payments to show on the Settle Up screen.
 */
public class SettleUpOutputData {

    private final List<TransferRow> transfers;
    private final String currencyCode;

    public SettleUpOutputData(List<TransferRow> transfers, String currencyCode) {
        this.transfers = Collections.unmodifiableList(new ArrayList<>(transfers));
        this.currencyCode = currencyCode;
    }

    public static SettleUpOutputData fromSuggestedTransfers(
            List<SuggestedTransfer> transfers, String currencyCode) {
        List<TransferRow> rows = new ArrayList<>();
        for (SuggestedTransfer transfer : transfers) {
            rows.add(new TransferRow(transfer.getFromEmail(), transfer.getToEmail(),
                    transfer.getAmount()));
        }
        return new SettleUpOutputData(rows, currencyCode);
    }

    public List<TransferRow> getTransfers() {
        return transfers;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public boolean isNothingToSettle() {
        return transfers.isEmpty();
    }

    public static class TransferRow {
        private final String fromEmail;
        private final String toEmail;
        private final BigDecimal amount;

        public TransferRow(String fromEmail, String toEmail, BigDecimal amount) {
            this.fromEmail = fromEmail;
            this.toEmail = toEmail;
            this.amount = amount;
        }

        public String getFromEmail() {
            return fromEmail;
        }

        public String getToEmail() {
            return toEmail;
        }

        public BigDecimal getAmount() {
            return amount;
        }
    }
}
