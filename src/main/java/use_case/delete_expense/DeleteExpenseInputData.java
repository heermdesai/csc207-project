package use_case.delete_expense;

/**
 * Which expense the user wants to delete.
 */
public class DeleteExpenseInputData {
    private final String expenseId;

    public DeleteExpenseInputData(String expenseId) {
        this.expenseId = expenseId;
    }

    String getExpenseId() {
        return expenseId;
    }
}
