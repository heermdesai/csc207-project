package use_case.view_dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One recent expense to show on the dashboard (description, group, payer, amount and date).
 */
public class RecentExpenseData {
    private final String description;
    private final String groupName;
    private final String payerName;
    private final boolean paidByYou;
    private final BigDecimal amount;
    private final String currency;
    private final LocalDate date;

    /**
     * Creates a new recent expense data.
     * @param description the description
     * @param groupName the group name
     * @param payerName the payer name
     * @param paidByYou the paid by you
     * @param amount the amount
     * @param currency the currency
     * @param date the date
     */
    public RecentExpenseData(String description, String groupName, String payerName, boolean paidByYou,
                             BigDecimal amount, String currency, LocalDate date) {
        this.description = description;
        this.groupName = groupName;
        this.payerName = payerName;
        this.paidByYou = paidByYou;
        this.amount = amount;
        this.currency = currency;
        this.date = date;
    }

    /**
     * Returns the description.
     * @return the description
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * Returns the payer name.
     * @return the payer name
     */
    public String getPayerName() {
        return this.payerName;
    }

    /**
     * Returns whether this recent expense data is paid by you.
     * @return true if paid by you, false otherwise
     */
    public boolean isPaidByYou() {
        return this.paidByYou;
    }

    /**
     * Returns the amount.
     * @return the amount
     */
    public BigDecimal getAmount() {
        return this.amount;
    }

    /**
     * Returns the currency.
     * @return the currency
     */
    public String getCurrency() {
        return this.currency;
    }

    /**
     * Returns the date.
     * @return the date
     */
    public LocalDate getDate() {
        return this.date;
    }
}
