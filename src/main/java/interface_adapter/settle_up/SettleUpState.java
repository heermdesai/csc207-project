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

    public List<PaymentRow> getTransfers() {
        return Collections.unmodifiableList(transfers);
    }

    public void setTransfers(List<PaymentRow> transfers) {
        this.transfers = new ArrayList<>(transfers);
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public boolean isNothingToSettle() {
        return transfers.isEmpty();
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public static class PaymentRow {
        private final String fromEmail;
        private final String toEmail;
        private final BigDecimal amount;

        public PaymentRow(String fromEmail, String toEmail, BigDecimal amount) {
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
