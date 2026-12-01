package use_case.edit_expense;

import java.math.BigDecimal;
import java.util.Map;

/**
 * The updated expense, so the presenter can redraw its row.
 */
public class EditExpenseOutputData {
    private final String expenseId;
    private final String description;
    private final BigDecimal amount;
    private final String currency;
    private final String payerEmail;
    private final Map<String, BigDecimal> shares;

    public EditExpenseOutputData(String expenseId, String description, BigDecimal amount,
                                 String currency, String payerEmail, Map<String, BigDecimal> shares) {
        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.shares = shares;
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
}
