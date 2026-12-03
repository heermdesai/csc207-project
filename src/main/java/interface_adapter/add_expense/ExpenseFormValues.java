package interface_adapter.add_expense;

import java.util.ArrayList;
import java.util.List;

/**
 * The values one expense was entered with, so the form can be filled in again when editing.
 */
public class ExpenseFormValues {
    private final String description;
    private final String amount;
    private final String currency;
    private final String payerEmail;
    private final List<String> participantEmails;

    public ExpenseFormValues(String description, String amount, String currency, String payerEmail,
                             List<String> participantEmails) {
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.participantEmails = new ArrayList<>(participantEmails);
    }

    public String getDescription() {
        return description;
    }

    public String getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPayerEmail() {
        return payerEmail;
    }

    public List<String> getParticipantEmails() {
        return new ArrayList<>(participantEmails);
    }
}
