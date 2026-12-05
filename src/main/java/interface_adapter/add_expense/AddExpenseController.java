package interface_adapter.add_expense;

import use_case.add_expense.AddExpenseInputBoundary;
import use_case.add_expense.AddExpenseInputData;

import java.util.List;

/**
 * Takes what the view collected and starts the Add Expense use case.
 */
public class AddExpenseController {
    private final AddExpenseInputBoundary addExpenseInteractor;

    /**
     * Creates a new add expense controller.
     * @param addExpenseInteractor the add expense interactor
     */
    public AddExpenseController(AddExpenseInputBoundary addExpenseInteractor) {
        this.addExpenseInteractor = addExpenseInteractor;
    }

    /**
     * Starts the Add Expense use case with what the user entered.
     * @param groupId the group id
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param participantEmails the participant emails
     */
    public void execute(String groupId, String description, String amount, String currency,
                        String payerEmail, List<String> participantEmails) {
        final AddExpenseInputData inputData = new AddExpenseInputData(
                groupId, description, amount, currency, payerEmail, participantEmails);
        this.addExpenseInteractor.execute(inputData);
    }
}
