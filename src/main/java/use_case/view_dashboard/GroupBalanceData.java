package use_case.view_dashboard;

import java.math.BigDecimal;

/**
 * The user's balance in one group (positive: they get money back, negative: they owe).
 */
public class GroupBalanceData {
    private final String groupName;
    private final String currency;
    private final BigDecimal balance;

    /**
     * Creates a new group balance data.
     * @param groupName the group name
     * @param currency the currency
     * @param balance the balance
     */
    public GroupBalanceData(String groupName, String currency, BigDecimal balance) {
        this.groupName = groupName;
        this.currency = currency;
        this.balance = balance;
    }

    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * Returns the currency.
     * @return the currency
     */
    public String getCurrency() {
        return this.currency;
    }

    /**
     * Returns the balance.
     * @return the balance
     */
    public BigDecimal getBalance() {
        return this.balance;
    }
}
