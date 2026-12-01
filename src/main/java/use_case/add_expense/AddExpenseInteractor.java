package use_case.add_expense;

import entity.Expense;
import entity.Group;
import entity.SplitStrategy;
import use_case.ExpenseInputChecker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * The Add Expense use case: check the input, create the expense, save it.
 */
public class AddExpenseInteractor implements AddExpenseInputBoundary {
    private final AddExpenseDataAccessInterface dataAccessObject;
    private final AddExpenseOutputBoundary presenter;
    private final SplitStrategy splitStrategy;

    public AddExpenseInteractor(AddExpenseDataAccessInterface dataAccessObject,
                                AddExpenseOutputBoundary presenter,
                                SplitStrategy splitStrategy) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
        this.splitStrategy = splitStrategy;
    }

    @Override
    public void execute(AddExpenseInputData input) {
        // 1. Find the group
        Group group = dataAccessObject.getGroup(input.getGroupId());
        if (group == null) {
            presenter.prepareFailView("Group not found.");
            return;
        }

        // 2. Check what the user entered (same checks as Edit Expense)
        String error = ExpenseInputChecker.check(group, input.getDescription(), input.getAmount(),
                input.getPayerEmail(), input.getParticipantEmails());
        if (error != null) {
            presenter.prepareFailView(error);
            return;
        }
        String description = input.getDescription().trim();
        BigDecimal amount = ExpenseInputChecker.toAmount(input.getAmount());
        String payerEmail = input.getPayerEmail();
        List<String> participantEmails = input.getParticipantEmails();

        // 3. Create and save the expense
        Expense expense = new Expense(UUID.randomUUID().toString(), group.getId(), description,
                payerEmail, participantEmails, amount, group.getBaseCurrency(),
                LocalDate.now(), splitStrategy);
        dataAccessObject.saveExpense(expense);

        // 4. Tell the presenter
        AddExpenseOutputData outputData = new AddExpenseOutputData(expense.getId(), description, amount,
                group.getBaseCurrency(), payerEmail, expense.getShares());
        presenter.prepareSuccessView(outputData);
    }
}
