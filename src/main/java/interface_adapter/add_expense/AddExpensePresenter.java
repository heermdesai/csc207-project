package interface_adapter.add_expense;

import use_case.add_expense.AddExpenseOutputBoundary;
import use_case.add_expense.AddExpenseOutputData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Turns the result into text for the screen and updates the view model.
 */
public class AddExpensePresenter implements AddExpenseOutputBoundary {
    private final AddExpenseViewModel addExpenseViewModel;

    public AddExpensePresenter(AddExpenseViewModel addExpenseViewModel) {
        this.addExpenseViewModel = addExpenseViewModel;
    }

    @Override
    public void prepareSuccessView(AddExpenseOutputData outputData) {
        String row = formatRow(outputData.getDescription(), outputData.getOriginalAmount(),
                outputData.getOriginalCurrency(), outputData.getAmount(), outputData.getCurrency(),
                outputData.getPayerEmail(), outputData.getShares());
        ExpenseFormValues values = new ExpenseFormValues(outputData.getDescription(),
                outputData.getOriginalAmount().toPlainString(), outputData.getOriginalCurrency(),
                outputData.getPayerEmail(),
                new ArrayList<>(outputData.getShares().keySet()));

        AddExpenseState state = addExpenseViewModel.getState();
        state.addExpenseRow(row);
        state.addExpenseId(outputData.getExpenseId());
        state.addExpenseValues(values);
        state.setErrorMessage(null);
        state.setSuccessMessage("Added " + outputData.getDescription() + ".");
        addExpenseViewModel.setState(state);
        addExpenseViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        AddExpenseState state = addExpenseViewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setSuccessMessage(null);
        addExpenseViewModel.setState(state);
        addExpenseViewModel.firePropertyChanged();
    }

    /**
     * The text for one row of the expense list, e.g.
     * "Dinner: 60.00 CAD paid by a@mail.com (a@mail.com 30.00, b@mail.com 30.00)".
     * Also used by the Edit Expense presenter, so rows look the same.
     */
    public static String formatRow(String description, BigDecimal originalAmount, String originalCurrency,
                                   BigDecimal amount, String currency,
                                   String payerEmail, Map<String, BigDecimal> shares) {
        List<String> shareTexts = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> share : shares.entrySet()) {
            shareTexts.add(share.getKey() + " " + share.getValue());
        }
        // Converted from another currency: show both, e.g. "50.00 EUR → 73.00 CAD"
        String amountText = amount + " " + currency;
        if (!originalCurrency.equals(currency)) {
            amountText = originalAmount + " " + originalCurrency + " → " + amountText;
        }
        return description + ": " + amountText + " paid by " + payerEmail
                + " (" + String.join(", ", shareTexts) + ")";
    }
}
