package use_case.edit_expense;

import java.util.List;

/**
 * Which expense to change, and its new values as the user entered them.
 */
public class EditExpenseInputData {
    private final String expenseId;
    private final String description;
    private final String amount;
    private final String currency;
    private final String payerEmail;
    private final List<String> participantEmails;

    /**
     * Creates a new edit expense input data.
     * @param expenseId the expense id
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param participantEmails the participant emails
     */
    public EditExpenseInputData(String expenseId, String description, String amount, String currency,
                                String payerEmail, List<String> participantEmails) {
        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.participantEmails = participantEmails;
    }

    String getExpenseId() {
        return this.expenseId;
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
