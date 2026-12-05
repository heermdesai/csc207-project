package use_case.view_balances;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Output Data for the View Balances Use Case.
 */
public class ViewBalancesOutputData {

    private final List<BalanceRow> balances;
    private final boolean allSettledUp;

    /**
     * Creates a new view balances output data.
     * @param balances the balances
     * @param allSettledUp the all settled up
     */
    public ViewBalancesOutputData(List<BalanceRow> balances, boolean allSettledUp) {
        this.balances = Collections.unmodifiableList(new ArrayList<>(balances));
        this.allSettledUp = allSettledUp;
    }

    /**
     * Returns the balances.
     * @return the balances
     */
    public List<BalanceRow> getBalances() {
        return this.balances;
    }

    /**
     * Returns whether this view balances output data is all settled up.
     * @return true if all settled up, false otherwise
     */
    public boolean isAllSettledUp() {
        return this.allSettledUp;
    }

    /**
     * One member's balance in the group (positive: they get money back, negative: they owe).
     */
    public static class BalanceRow {
        private final String memberEmail;
        private final BigDecimal amount;
        private final String currencyCode;

        /**
         * Creates a new balance row.
         * @param memberEmail the member email
         * @param amount the amount
         * @param currencyCode the currency code
         */
        public BalanceRow(String memberEmail, BigDecimal amount, String currencyCode) {
            this.memberEmail = memberEmail;
            this.amount = amount;
            this.currencyCode = currencyCode;
        }

        /**
         * Returns the member email.
         * @return the member email
         */
        public String getMemberEmail() {
            return this.memberEmail;
        }

        /**
         * Returns the amount.
         * @return the amount
         */
        public BigDecimal getAmount() {
            return this.amount;
        }

        /**
         * Returns the currency code.
         * @return the currency code
         */
        public String getCurrencyCode() {
            return this.currencyCode;
        }
    }
}
