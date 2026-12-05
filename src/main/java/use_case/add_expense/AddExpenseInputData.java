package use_case.add_expense;

import java.util.List;

/**
 * What the user entered on the Add Expense screen.
 */
public class AddExpenseInputData {
    private final String groupId;
    private final String description;
    private final String amount;
    private final String currency;
    private final String payerEmail;
    private final List<String> participantEmails;

    /**
     * Creates a new add expense input data.
     * @param groupId the group id
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param participantEmails the participant emails
     */
    public AddExpenseInputData(String groupId, String description, String amount, String currency,
                               String payerEmail, List<String> participantEmails) {
        this.groupId = groupId;
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.participantEmails = participantEmails;
    }

    String getGroupId() {
        return this.groupId;
    }

    String getDescription() {
        return this.description;
    }

    String getAmount() {
        return this.amount;
    }

    String getCurrency() {
        return this.currency;
    }

    String getPayerEmail() {
        return this.payerEmail;
    }

    List<String> getParticipantEmails() {
        return this.participantEmails;
    }
}
