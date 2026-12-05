package use_case.edit_expense;

import entity.Expense;
import entity.Group;
import entity.SplitStrategy;
import use_case.ExchangeRateDataAccessInterface;
import use_case.ExchangeRateException;
import use_case.ExpenseInputChecker;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The Edit Expense use case: check the expense exists, check the new values,
 * then replace the old expense with an updated one (same id).
 */
public class EditExpenseInteractor implements EditExpenseInputBoundary {
    private final EditExpenseDataAccessInterface dataAccessObject;
    private final EditExpenseOutputBoundary presenter;
    private final SplitStrategy splitStrategy;
    private final ExchangeRateDataAccessInterface exchangeRates;

    public EditExpenseInteractor(EditExpenseDataAccessInterface dataAccessObject,
                                 EditExpenseOutputBoundary presenter,
                                 SplitStrategy splitStrategy,
                                 ExchangeRateDataAccessInterface exchangeRates) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
        this.splitStrategy = splitStrategy;
        this.exchangeRates = exchangeRates;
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
        BigDecimal originalAmount = ExpenseInputChecker.toAmount(input.getAmount());

        // 4. Work out the rate:
        //    same currency as before -> keep the old rate (the rate from the day it was paid)
        //    the group's currency    -> 1
        //    a new other currency    -> ask for today's rate
        String baseCurrency = group.getBaseCurrency();
        String originalCurrency = input.getCurrency();
        if (originalCurrency == null || originalCurrency.isBlank()) {
            originalCurrency = oldExpense.getOriginalCurrency();
        }
        BigDecimal rate;
        if (originalCurrency.equals(oldExpense.getOriginalCurrency())) {
            rate = oldExpense.getExchangeRate();
        }
        else if (originalCurrency.equals(baseCurrency)) {
            rate = BigDecimal.ONE;
        }
        else {
            try {
                rate = exchangeRates.getRate(originalCurrency, baseCurrency);
            }
            catch (ExchangeRateException e) {
                presenter.prepareFailView(e.getMessage());
                return;
            }
        }
        BigDecimal amount = originalAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0) {
            // e.g. 0.01 JPY is less than one cent in CAD
            presenter.prepareFailView("Amount is too small after converting to " + baseCurrency + ".");
            return;
        }

        // 5. Build the updated expense: same id, group and date; new values
        Expense newExpense = new Expense(oldExpense.getId(), oldExpense.getGroupId(), description,
                input.getPayerEmail(), input.getParticipantEmails(), amount, baseCurrency,
                oldExpense.getDate(), splitStrategy, originalAmount, originalCurrency, rate);
        dataAccessObject.replaceExpense(newExpense);

        // 6. Tell the presenter
        EditExpenseOutputData outputData = new EditExpenseOutputData(newExpense.getId(), description,
                amount, newExpense.getCurrency(), newExpense.getPayerEmail(), newExpense.getShares(),
                originalAmount, originalCurrency);
        presenter.prepareSuccessView(outputData);
    }
}
