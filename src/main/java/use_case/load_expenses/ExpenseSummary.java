package use_case.load_expenses;

import java.math.BigDecimal;
import java.util.Map;

/**
 * One saved expense, as plain data for the presenter (no entity).
 */
public class ExpenseSummary {
    private final String expenseId;
    private final String description;
    private final BigDecimal amount;
    private final String currency;
    private final String payerEmail;
    private final Map<String, BigDecimal> shares;
    private final BigDecimal originalAmount;
    private final String originalCurrency;

    public ExpenseSummary(String expenseId, String description, BigDecimal amount, String currency,
                          String payerEmail, Map<String, BigDecimal> shares,
                          BigDecimal originalAmount, String originalCurrency) {
        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.shares = shares;
        this.originalAmount = originalAmount;
        this.originalCurrency = originalCurrency;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPayerEmail() {
        return payerEmail;
    }

    public Map<String, BigDecimal> getShares() {
        return shares;
    }

    /** The amount as the user typed it, before converting (same as getAmount() if no conversion). */
    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public String getOriginalCurrency() {
        return originalCurrency;
    }
}
