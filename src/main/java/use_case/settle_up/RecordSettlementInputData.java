package use_case.settle_up;

/**
 * The input for recording a payment: the group, who paid, who was paid, and how much.
 */
public class RecordSettlementInputData {

    private final String groupId;
    private final String fromEmail;
    private final String toEmail;
    private final String amount;

    /**
     * Creates a new record settlement input data.
     * @param groupId the group id
     * @param fromEmail the from email
     * @param toEmail the to email
     * @param amount the amount
     */
    public RecordSettlementInputData(String groupId, String fromEmail, String toEmail, String amount) {
        this.groupId = groupId;
        this.fromEmail = fromEmail;
        this.toEmail = toEmail;
        this.amount = amount;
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
    public String getAmount() {
        return this.amount;
    }
}
