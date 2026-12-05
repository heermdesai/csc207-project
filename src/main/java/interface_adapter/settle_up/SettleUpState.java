package interface_adapter.settle_up;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Data displayed by the Settle Up screen.
 */
public class SettleUpState {

    private List<PaymentRow> transfers = new ArrayList<>();
    private String currencyCode;
    private String error;

    /**
     * Returns the transfers.
     * @return the transfers
     */
    public List<PaymentRow> getTransfers() {
        return Collections.unmodifiableList(this.transfers);
    }

    /**
     * Sets the transfers.
     * @param transfers the new transfers
     */
    public void setTransfers(List<PaymentRow> transfers) {
        this.transfers = new ArrayList<>(transfers);
    }

    /**
     * Returns the currency code.
     * @return the currency code
     */
    public String getCurrencyCode() {
        return this.currencyCode;
    }

    /**
     * Sets the currency code.
     * @param currencyCode the new currency code
     */
    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    /**
     * Returns whether this settle up state is nothing to settle.
     * @return true if nothing to settle, false otherwise
     */
    public boolean isNothingToSettle() {
        return this.transfers.isEmpty();
    }

    /**
     * Returns the error.
     * @return the error
     */
    public String getError() {
        return this.error;
    }

    /**
     * Sets the error.
     * @param error the new error
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * One suggested payment shown in the Settle up window: who pays whom, and how much.
     */
    public static class PaymentRow {
        private final String fromEmail;
        private final String toEmail;
        private final BigDecimal amount;

        /**
         * Creates a new payment row.
         * @param fromEmail the from email
         * @param toEmail the to email
         * @param amount the amount
         */
        public PaymentRow(String fromEmail, String toEmail, BigDecimal amount) {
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
