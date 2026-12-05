package use_case.delete_group;

/**
 * The name of the group that was deleted, so the screen can say which one.
 */
public class DeleteGroupOutputData {
    private final String groupName;

    /**
     * Creates a new delete group output data.
     * @param groupName the group name
     */
    public DeleteGroupOutputData(String groupName) {
        this.groupName = groupName;
    }

    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }
}
