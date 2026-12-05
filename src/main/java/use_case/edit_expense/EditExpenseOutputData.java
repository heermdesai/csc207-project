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
    private final BigDecimal originalAmount;
    private final String originalCurrency;

    /**
     * Creates a new edit expense output data.
     * @param expenseId the expense id
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param shares the shares
     * @param originalAmount the original amount
     * @param originalCurrency the original currency
     */
    public EditExpenseOutputData(String expenseId, String description, BigDecimal amount,
                                 String currency, String payerEmail, Map<String, BigDecimal> shares,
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

    /**
     * Returns the expense id.
     * @return the expense id
     */
    public String getExpenseId() {
        return this.expenseId;
    }

    /**
     * Returns the description.
     * @return the description
     */
    public String getDescription() {
        return this.description;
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
     * Returns the payer email.
     * @return the payer email
     */
    public String getPayerEmail() {
        return this.payerEmail;
    }

    /**
     * Returns the shares.
     * @return the shares
     */
    public Map<String, BigDecimal> getShares() {
        return this.shares;
    }

    /** The amount as the user typed it, before converting (same as getAmount() if no conversion). */
    public BigDecimal getOriginalAmount() {
        return this.originalAmount;
    }

    /**
     * Returns the original currency.
     * @return the original currency
     */
    public String getOriginalCurrency() {
        return this.originalCurrency;
    }
}
