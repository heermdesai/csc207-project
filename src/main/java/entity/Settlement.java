package entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A recorded payment from one member to another. Immutable.
 *  People are identified by email, like in Group and Expense.
 */
public class Settlement {

    private final String id;
    private final String groupId;
    private final String fromEmail;
    private final String toEmail;
    private final BigDecimal amount;
    private final LocalDate date;

    /**
     * Creates a new settlement.
     * @param id the id
     * @param groupId the group id
     * @param fromEmail the from email
     * @param toEmail the to email
     * @param amount the amount
     * @param date the date
     */
    public Settlement(String id, String groupId, String fromEmail, String toEmail,
                      BigDecimal amount, LocalDate date) {
        if (fromEmail.equals(toEmail)) {
            throw new IllegalArgumentException("A member cannot pay themselves.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Settlement amount must be positive.");
        }
        this.id = id;
        this.groupId = groupId;
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
        this.amount = amount;
        this.date = date;
    }

    /**
     * Returns the id.
     * @return the id
     */
    public String getId() {
        return this.id;
    }
    /**
     * Returns the group id.
     * @return the group id
     */
    public String getGroupId() {
        return this.groupId;
    }
    /**
     * Returns the from email.
     * @return the from email
     */
    public String getFromEmail() {
        return this.fromEmail;
    }
    /**
     * Returns the to email.
     * @return the to email
     */
    public String getToEmail() {
        return this.toEmail;
    }
    /**
     * Returns the amount.
     * @return the amount
     */
    public BigDecimal getAmount() {
        return this.amount;
    }
    /**
     * Returns the date.
     * @return the date
     */
    public LocalDate getDate() {
        return this.date;
    }
}
