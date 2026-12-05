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
        return expenseId;
    }

    String getDescription() {
        return description;
    }

    String getAmount() {
        return amount;
    }

    String getCurrency() {
        return currency;
    }

    String getPayerEmail() {
        return payerEmail;
    }

    List<String> getParticipantEmails() {
        return participantEmails;
    }
}
