package entity;

import java.math.BigDecimal;

/**
 * A suggested payment from one group member to another.
 */
public class SuggestedTransfer {

    private final String fromEmail;
    private final String toEmail;
    private final BigDecimal amount;

    /**
     * Creates a new SuggestedTransfer.
     * @param fromEmail - the email of the person who should pay
     * @param toEmail - the email of the person who should receive the payment
     * @param amount - the amount of money to be paid
     */
    public SuggestedTransfer(String fromEmail, String toEmail, BigDecimal amount) {
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
        this.amount = amount;
    }

    /**
     * Returns the email of the person who should pay.
     */
    public String getFromEmail() {
        return this.fromEmail;
    }

    /**
     * Returns the email of the person who should receive the payment.
     */
    public String getToEmail() {
        return this.toEmail;
    }

    /**
     * Returns the amount of money to be paid.
     */
    public BigDecimal getAmount() {
        return this.amount;
    }
}
