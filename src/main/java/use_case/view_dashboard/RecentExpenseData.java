package use_case.view_dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RecentExpenseData {
    private final String description;
    private final String groupName;
    private final String payerName;
    private final boolean paidByYou;
    private final BigDecimal amount;
    private final String currency;
    private final LocalDate date;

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

    public String getDescription() {
        return description;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getPayerName() {
        return payerName;
    }

    public boolean isPaidByYou() {
        return paidByYou;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public LocalDate getDate() {
        return date;
    }
}
