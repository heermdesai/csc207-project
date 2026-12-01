package use_case.delete_expense;

/**
 * Which expense was deleted, so the presenter can remove its row.
 */
public class DeleteExpenseOutputData {
    private final String expenseId;
    private final String description;

    public DeleteExpenseOutputData(String expenseId, String description) {
        this.expenseId = expenseId;
        this.description = description;
    }

    public String getExpenseId() {
        return expenseId;
    }

    public String getDescription() {
        return description;
    }
}
