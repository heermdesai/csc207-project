package use_case.delete_group;

/**
 * Which group to delete, and who is asking.
 */
public class DeleteGroupInputData {
    private final String groupId;
    private final String email;

    public DeleteGroupInputData(String groupId, String email) {
        this.groupId = groupId;
        this.email = email;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getEmail() {
        return email;
    }
}
