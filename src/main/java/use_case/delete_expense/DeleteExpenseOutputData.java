package use_case.delete_expense;

/**
 * Which expense was deleted, so the presenter can remove its row.
 */
public class DeleteExpenseOutputData {
    private final String expenseId;
    private final String description;

    /**
     * Creates a new delete expense output data.
     * @param expenseId the expense id
     * @param description the description
     */
    public DeleteExpenseOutputData(String expenseId, String description) {
        this.expenseId = expenseId;
        this.description = description;
    }

    /**
     * Returns the expense id.
     * @return the expense id
     */
    public String getExpenseId() {
        return this.expenseId;
    }

    /**
     * Returns the description.
     * @return the description
     */
    public String getDescription() {
        return this.description;
    }
}
