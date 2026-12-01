package use_case.delete_group;

/**
 * The name of the group that was deleted, so the screen can say which one.
 */
public class DeleteGroupOutputData {
    private final String groupName;

    public DeleteGroupOutputData(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }
}
