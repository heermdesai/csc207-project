package use_case.view_balances;

/**
 * Input data for the View Balances Use Case.
 */
public class ViewBalancesInputData {

    private final String groupId;

    /**
     * Creates a new view balances input data.
     * @param groupId the group id
     */
    public ViewBalancesInputData(String groupId) {
        this.groupId = groupId;
    }

    /**
     * Returns the group id.
     * @return the group id
     */
    public String getGroupId() {
        return this.groupId;
    }
}
