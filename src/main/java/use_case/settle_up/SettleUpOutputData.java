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

    /**
     * Creates a new settle up output data.
     * @param transfers the transfers
     * @param currencyCode the currency code
     */
    public SettleUpOutputData(List<TransferRow> transfers, String currencyCode) {
        this.transfers = Collections.unmodifiableList(new ArrayList<>(transfers));
        this.currencyCode = currencyCode;
    }

    /**
     * Builds a settle up output data from suggested transfers.
     * @param transfers the transfers
     * @param currencyCode the currency code
     * @return the settle up output data
     */
    public static SettleUpOutputData fromSuggestedTransfers(
            List<SuggestedTransfer> transfers, String currencyCode) {
        final List<TransferRow> rows = new ArrayList<>();
        for (SuggestedTransfer transfer : transfers) {
            rows.add(new TransferRow(transfer.getFromEmail(), transfer.getToEmail(),
                    transfer.getAmount()));
        }
        return new SettleUpOutputData(rows, currencyCode);
    }

    /**
     * Returns the transfers.
     * @return the transfers
     */
    public List<TransferRow> getTransfers() {
        return this.transfers;
    }

    /**
     * Returns the currency code.
     * @return the currency code
     */
    public String getCurrencyCode() {
        return this.currencyCode;
    }

    /**
     * Returns whether this settle up output data is nothing to settle.
     * @return true if nothing to settle, false otherwise
     */
    public boolean isNothingToSettle() {
        return this.transfers.isEmpty();
    }

    /**
     * One suggested payment: who pays whom, and how much.
     */
    public static class TransferRow {
        private final String fromEmail;
        private final String toEmail;
        private final BigDecimal amount;

        /**
         * Creates a new transfer row.
         * @param fromEmail the from email
         * @param toEmail the to email
         * @param amount the amount
         */
        public TransferRow(String fromEmail, String toEmail, BigDecimal amount) {
            this.fromEmail = fromEmail;
            this.toEmail = toEmail;
            this.amount = amount;
        }

        /**
         * Returns the from email.
         * @return the from email
         */
        public String getFromEmail() {
            return this.fromEmail;
        }

        /**
         * Returns the to email.
         * @return the to email
         */
        public String getToEmail() {
            return this.toEmail;
        }

        /**
         * Returns the amount.
         * @return the amount
         */
        public BigDecimal getAmount() {
            return this.amount;
        }
    }
}
