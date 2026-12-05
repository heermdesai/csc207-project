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

    /**
     * Creates a new edit expense interactor.
     * @param dataAccessObject the data access object
     * @param presenter the presenter
     * @param splitStrategy the split strategy
     * @param exchangeRates the exchange rates
     */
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
        final Expense oldExpense = this.dataAccessObject.getExpense(input.getExpenseId());
        if (oldExpense == null) {
            this.presenter.prepareFailView("This expense no longer exists.");
        }
        else {
            // 2. Find its group
            final Group group = this.dataAccessObject.getGroup(oldExpense.getGroupId());
            if (group == null) {
                this.presenter.prepareFailView("Group not found.");
            }
            else {
                // 3. Check the new values (same checks as Add Expense).
                //    If anything is wrong, nothing is saved, so the original stays unchanged.
                final String error = ExpenseInputChecker.check(group, input.getDescription(), input.getAmount(),
                        input.getPayerEmail(), input.getParticipantEmails());
                if (error != null) {
                    this.presenter.prepareFailView(error);
                }
                else {
                    convertAndReplace(oldExpense, group, input);
                }
            }
        }
    }

    /**
     * Works out the exchange rate for the checked values, then replaces the old expense.
     * @param oldExpense the expense being edited
     * @param group the expense's group
     * @param input the new values (already checked)
     */
    private void convertAndReplace(Expense oldExpense, Group group, EditExpenseInputData input) {
        final String description = input.getDescription().trim();
        final BigDecimal originalAmount = ExpenseInputChecker.toAmount(input.getAmount());

        // 4. Work out the rate:
        //    same currency as before -> keep the old rate (the rate from the day it was paid)
        //    the group's currency    -> 1
        //    a new other currency    -> ask for today's rate
        final String baseCurrency = group.getBaseCurrency();
        String originalCurrency = input.getCurrency();
        if (originalCurrency == null || originalCurrency.isBlank()) {
            originalCurrency = oldExpense.getOriginalCurrency();
        }
        BigDecimal rate = BigDecimal.ONE;
        String rateError = null;
        if (originalCurrency.equals(oldExpense.getOriginalCurrency())) {
            rate = oldExpense.getExchangeRate();
        }
        else if (!originalCurrency.equals(baseCurrency)) {
            try {
                rate = this.exchangeRates.getRate(originalCurrency, baseCurrency);
            }
            catch (ExchangeRateException e) {
                rateError = e.getMessage();
            }
        }
        final BigDecimal amount = originalAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (rateError != null) {
            this.presenter.prepareFailView(rateError);
        }
        else if (amount.signum() <= 0) {
            // e.g. 0.01 JPY is less than one cent in CAD
            this.presenter.prepareFailView("Amount is too small after converting to " + baseCurrency + ".");
        }
        else {
            // 5. Build the updated expense: same id, group and date; new values
            final Expense newExpense = new Expense(oldExpense.getId(), oldExpense.getGroupId(), description,
                    input.getPayerEmail(), input.getParticipantEmails(), amount, baseCurrency,
                    oldExpense.getDate(), this.splitStrategy, originalAmount, originalCurrency, rate);
            this.dataAccessObject.replaceExpense(newExpense);

            // 6. Tell the presenter
            final EditExpenseOutputData outputData = new EditExpenseOutputData(newExpense.getId(), description,
                    amount, newExpense.getCurrency(), newExpense.getPayerEmail(), newExpense.getShares(),
                    originalAmount, originalCurrency);
            this.presenter.prepareSuccessView(outputData);
        }
    }
}
