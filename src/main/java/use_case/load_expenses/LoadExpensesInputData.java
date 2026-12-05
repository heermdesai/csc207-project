package use_case.load_expenses;

/**
 * Which group's expenses to load.
 */
public class LoadExpensesInputData {
    private final String groupId;

    /**
     * Creates a new load expenses input data.
     * @param groupId the group id
     */
    public LoadExpensesInputData(String groupId) {
        this.groupId = groupId;
    }

    String getGroupId() {
        return this.groupId;
    }
}
