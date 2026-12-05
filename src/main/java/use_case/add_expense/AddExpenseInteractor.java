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
        BigDecimal originalAmount = ExpenseInputChecker.toAmount(input.getAmount());
        String payerEmail = input.getPayerEmail();
        List<String> participantEmails = input.getParticipantEmails();

        // 3. Convert to the group's currency (no currency chosen = the group's currency)
        String baseCurrency = group.getBaseCurrency();
        String originalCurrency = input.getCurrency();
        if (originalCurrency == null || originalCurrency.isBlank()) {
            originalCurrency = baseCurrency;
        }
        BigDecimal rate = BigDecimal.ONE;
        if (!originalCurrency.equals(baseCurrency)) {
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

        // 4. Create and save the expense (split uses the converted amount)
        Expense expense = new Expense(UUID.randomUUID().toString(), group.getId(), description,
                payerEmail, participantEmails, amount, baseCurrency,
                LocalDate.now(), splitStrategy, originalAmount, originalCurrency, rate);
        dataAccessObject.saveExpense(expense);

        // 5. Tell the presenter
        AddExpenseOutputData outputData = new AddExpenseOutputData(expense.getId(), description, amount,
                baseCurrency, payerEmail, expense.getShares(), originalAmount, originalCurrency);
        presenter.prepareSuccessView(outputData);
    }
}
