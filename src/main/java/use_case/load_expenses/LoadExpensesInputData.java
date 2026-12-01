package use_case.load_expenses;

/**
 * Which group's expenses to load.
 */
public class LoadExpensesInputData {
    private final String groupId;

    public LoadExpensesInputData(String groupId) {
        this.groupId = groupId;
    }

    String getGroupId() {
        return groupId;
    }
}
