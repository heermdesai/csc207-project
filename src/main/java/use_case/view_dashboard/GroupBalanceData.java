package use_case.view_dashboard;

import java.math.BigDecimal;

public class GroupBalanceData {
    private final String groupName;
    private final String currency;
    private final BigDecimal balance;

    public GroupBalanceData(String groupName, String currency, BigDecimal balance) {
        this.groupName = groupName;
        this.currency = currency;
        this.balance = balance;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
