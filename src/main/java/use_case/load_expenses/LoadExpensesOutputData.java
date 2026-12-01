package use_case.load_expenses;

import java.util.List;

/**
 * Every saved expense of the group, oldest first.
 */
public class LoadExpensesOutputData {
    private final List<ExpenseSummary> expenses;

    public LoadExpensesOutputData(List<ExpenseSummary> expenses) {
        this.expenses = expenses;
    }

    public List<ExpenseSummary> getExpenses() {
        return expenses;
    }
}
