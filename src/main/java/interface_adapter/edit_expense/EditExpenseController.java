package interface_adapter.edit_expense;

import use_case.edit_expense.EditExpenseInputBoundary;
import use_case.edit_expense.EditExpenseInputData;

import java.util.List;

/**
 * Takes the edited values from the view and starts the Edit Expense use case.
 */
public class EditExpenseController {
    private final EditExpenseInputBoundary editExpenseInteractor;

    public EditExpenseController(EditExpenseInputBoundary editExpenseInteractor) {
        this.editExpenseInteractor = editExpenseInteractor;
    }

    public void execute(String expenseId, String description, String amount, String currency,
                        String payerEmail, List<String> participantEmails) {
        EditExpenseInputData inputData = new EditExpenseInputData(
                expenseId, description, amount, currency, payerEmail, participantEmails);
        editExpenseInteractor.execute(inputData);
    }
}
