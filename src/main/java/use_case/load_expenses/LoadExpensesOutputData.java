package use_case.load_expenses;

import java.util.List;

/**
 * Every saved expense of the group, oldest first.
 */
public class LoadExpensesOutputData {
    private final List<ExpenseSummary> expenses;

    /**
     * Creates a new load expenses output data.
     * @param expenses the expenses
     */
    public LoadExpensesOutputData(List<ExpenseSummary> expenses) {
        this.expenses = expenses;
    }

    /**
     * Returns the expenses.
     * @return the expenses
     */
    public List<ExpenseSummary> getExpenses() {
        return this.expenses;
    }
}
