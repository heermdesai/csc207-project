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

    /**
     * Creates a new expense form values.
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param participantEmails the participant emails
     */
    public ExpenseFormValues(String description, String amount, String currency, String payerEmail,
                             List<String> participantEmails) {
        this.description = description;
        this.amount = amount;
        this.currency = currency;
        this.payerEmail = payerEmail;
        this.participantEmails = new ArrayList<>(participantEmails);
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
    public String getAmount() {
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
     * Returns the participant emails.
     * @return the participant emails
     */
    public List<String> getParticipantEmails() {
        return new ArrayList<>(this.participantEmails);
    }
}
