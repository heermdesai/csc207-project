package use_case;

import entity.Group;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * The input checks shared by Add Expense and Edit Expense, so they aren't written twice.
 */
public class ExpenseInputChecker {

    /**
     * Checks what the user entered for an expense.
     * Returns an error message to show, or null if everything is fine.
     */
    public static String check(Group group, String description, String amountText,
                               String payerEmail, List<String> participantEmails) {
        // Description
        if (description.trim().isEmpty()) {
            return "Description cannot be empty.";
        }

        // Amount
        if (amountText.trim().isEmpty()) {
            return "Amount cannot be empty.";
        }
        final BigDecimal amount;
        try {
            amount = toAmount(amountText);
        }
        catch (NumberFormatException e) {
            return "Amount must be a number.";
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Amount must be greater than zero.";
        }

        // Payer
        if (payerEmail == null) {
            return "Please choose who paid.";
        }
        if (!group.isMember(payerEmail)) {
            return payerEmail + " is not a member of this group.";
        }

        // Participants
        if (participantEmails.isEmpty()) {
            return "Please choose at least one person involved.";
        }
        for (String email : participantEmails) {
            if (!group.isMember(email)) {
                return email + " is not a member of this group.";
            }
        }
        return null;
    }

    /** Turns the typed amount into a number rounded to cents, e.g. "10" -> 10.00. */
    public static BigDecimal toAmount(String amountText) {
        return new BigDecimal(amountText.trim()).setScale(2, RoundingMode.HALF_UP);
    }
}
