package interface_adapter.edit_expense;

import use_case.edit_expense.EditExpenseInputBoundary;
import use_case.edit_expense.EditExpenseInputData;

import java.util.List;

/**
 * Takes the edited values from the view and starts the Edit Expense use case.
 */
public class EditExpenseController {
    private final EditExpenseInputBoundary editExpenseInteractor;

    /**
     * Creates a new edit expense controller.
     * @param editExpenseInteractor the edit expense interactor
     */
    public EditExpenseController(EditExpenseInputBoundary editExpenseInteractor) {
        this.editExpenseInteractor = editExpenseInteractor;
    }

    /**
     * Starts the Edit Expense use case with what the user entered.
     * @param expenseId the expense id
     * @param description the description
     * @param amount the amount
     * @param currency the currency
     * @param payerEmail the payer email
     * @param participantEmails the participant emails
     */
    public void execute(String expenseId, String description, String amount, String currency,
                        String payerEmail, List<String> participantEmails) {
        final EditExpenseInputData inputData = new EditExpenseInputData(
                expenseId, description, amount, currency, payerEmail, participantEmails);
        this.editExpenseInteractor.execute(inputData);
    }
}
