package use_case.edit_expense;

import entity.Expense;
import entity.Group;
import entity.SplitStrategy;
import use_case.ExpenseInputChecker;

import java.math.BigDecimal;

/**
 * The Edit Expense use case: check the expense exists, check the new values,
 * then replace the old expense with an updated one (same id).
 */
public class EditExpenseInteractor implements EditExpenseInputBoundary {
    private final EditExpenseDataAccessInterface dataAccessObject;
    private final EditExpenseOutputBoundary presenter;
    private final SplitStrategy splitStrategy;

    public EditExpenseInteractor(EditExpenseDataAccessInterface dataAccessObject,
                                 EditExpenseOutputBoundary presenter,
                                 SplitStrategy splitStrategy) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
        this.splitStrategy = splitStrategy;
    }

    @Override
    public void execute(EditExpenseInputData input) {
        // 1. Find the expense being edited
        Expense oldExpense = dataAccessObject.getExpense(input.getExpenseId());
        if (oldExpense == null) {
            presenter.prepareFailView("This expense no longer exists.");
            return;
        }

        // 2. Find its group
        Group group = dataAccessObject.getGroup(oldExpense.getGroupId());
        if (group == null) {
            presenter.prepareFailView("Group not found.");
            return;
        }

        // 3. Check the new values (same checks as Add Expense).
        //    If anything is wrong, nothing is saved, so the original stays unchanged.
        String error = ExpenseInputChecker.check(group, input.getDescription(), input.getAmount(),
                input.getPayerEmail(), input.getParticipantEmails());
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }
        String description = input.getDescription().trim();
        BigDecimal amount = ExpenseInputChecker.toAmount(input.getAmount());

        // 4. Build the updated expense: same id, group, currency and date; new values
        Expense newExpense = new Expense(oldExpense.getId(), oldExpense.getGroupId(), description,
                input.getPayerEmail(), input.getParticipantEmails(), amount, oldExpense.getCurrency(),
                oldExpense.getDate(), splitStrategy);
        dataAccessObject.replaceExpense(newExpense);

        // 5. Tell the presenter
        EditExpenseOutputData outputData = new EditExpenseOutputData(newExpense.getId(), description,
                amount, newExpense.getCurrency(), newExpense.getPayerEmail(), newExpense.getShares());
        presenter.prepareSuccessView(outputData);
    }
}
