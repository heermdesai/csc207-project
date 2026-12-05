package use_case.add_expense;

import entity.Expense;
import entity.Group;
import entity.SplitStrategy;
import use_case.ExchangeRateDataAccessInterface;
import use_case.ExchangeRateException;
import use_case.ExpenseInputChecker;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final ExchangeRateDataAccessInterface exchangeRates;

    /**
     * Creates a new add expense interactor.
     * @param dataAccessObject the data access object
     * @param presenter the presenter
     * @param splitStrategy the split strategy
     * @param exchangeRates the exchange rates
     */
    public AddExpenseInteractor(AddExpenseDataAccessInterface dataAccessObject,
                                AddExpenseOutputBoundary presenter,
                                SplitStrategy splitStrategy,
                                ExchangeRateDataAccessInterface exchangeRates) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
        this.splitStrategy = splitStrategy;
        this.exchangeRates = exchangeRates;
    }

    @Override
    public void execute(AddExpenseInputData input) {
        // 1. Find the group
        final Group group = this.dataAccessObject.getGroup(input.getGroupId());
        if (group == null) {
            this.presenter.prepareFailView("Group not found.");
        }
        else {
            // 2. Check what the user entered (same checks as Edit Expense)
            final String error = ExpenseInputChecker.check(group, input.getDescription(), input.getAmount(),
                    input.getPayerEmail(), input.getParticipantEmails());
            if (error != null) {
                this.presenter.prepareFailView(error);
            }
            else {
                convertAndSave(group, input);
            }
        }
    }

    /**
     * Converts the checked amount to the group's currency, then saves the expense.
     * @param group the expense's group
     * @param input what the user entered (already checked)
     */
    private void convertAndSave(Group group, AddExpenseInputData input) {
        final String description = input.getDescription().trim();
        final BigDecimal originalAmount = ExpenseInputChecker.toAmount(input.getAmount());
        final String payerEmail = input.getPayerEmail();
        final List<String> participantEmails = input.getParticipantEmails();

        // 3. Convert to the group's currency (no currency chosen = the group's currency)
        final String baseCurrency = group.getBaseCurrency();
        String originalCurrency = input.getCurrency();
        if (originalCurrency == null || originalCurrency.isBlank()) {
            originalCurrency = baseCurrency;
        }
        BigDecimal rate = BigDecimal.ONE;
        String rateError = null;
        if (!originalCurrency.equals(baseCurrency)) {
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
            // 4. Create and save the expense (split uses the converted amount)
            final Expense expense = new Expense(UUID.randomUUID().toString(), group.getId(), description,
                    payerEmail, participantEmails, amount, baseCurrency,
                    LocalDate.now(), this.splitStrategy, originalAmount, originalCurrency, rate);
            this.dataAccessObject.saveExpense(expense);

            // 5. Tell the presenter
            final AddExpenseOutputData outputData = new AddExpenseOutputData(expense.getId(), description, amount,
                    baseCurrency, payerEmail, expense.getShares(), originalAmount, originalCurrency);
            this.presenter.prepareSuccessView(outputData);
        }
    }
}
