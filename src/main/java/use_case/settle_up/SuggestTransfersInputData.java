package use_case.settle_up;

/**
 * The input for suggesting payments: which group to settle up.
 */
public class SuggestTransfersInputData {

    private final String groupId;

    /**
     * Creates a new suggest transfers input data.
     * @param groupId the group id
     */
    public SuggestTransfersInputData(String groupId) {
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
