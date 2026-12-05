package use_case.load_expenses;

import entity.Expense;

import java.util.ArrayList;
import java.util.List;

/**
 * The Load Expenses use case: read a group's saved expenses so the expense list can show them.
 */
public class LoadExpensesInteractor implements LoadExpensesInputBoundary {
    private final LoadExpensesDataAccessInterface dataAccessObject;
    private final LoadExpensesOutputBoundary presenter;

    /**
     * Creates a new load expenses interactor.
     * @param dataAccessObject the data access object
     * @param presenter the presenter
     */
    public LoadExpensesInteractor(LoadExpensesDataAccessInterface dataAccessObject,
                                  LoadExpensesOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(LoadExpensesInputData input) {
        final List<ExpenseSummary> summaries = new ArrayList<>();
        for (Expense expense : this.dataAccessObject.getExpenses(input.getGroupId())) {
            summaries.add(new ExpenseSummary(expense.getId(), expense.getDescription(), expense.getAmount(),
                    expense.getCurrency(), expense.getPayerEmail(), expense.getShares(),
                    expense.getOriginalAmount(), expense.getOriginalCurrency()));
        }
        this.presenter.prepareSuccessView(new LoadExpensesOutputData(summaries));
    }
}
