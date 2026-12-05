package use_case.delete_expense;

/**
 * Which expense the user wants to delete.
 */
public class DeleteExpenseInputData {
    private final String expenseId;

    /**
     * Creates a new delete expense input data.
     * @param expenseId the expense id
     */
    public DeleteExpenseInputData(String expenseId) {
        this.expenseId = expenseId;
    }

    String getExpenseId() {
        return this.expenseId;
    }
}
