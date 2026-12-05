package use_case.delete_group;

/**
 * Which group to delete, and who is asking.
 */
public class DeleteGroupInputData {
    private final String groupId;
    private final String email;

    /**
     * Creates a new delete group input data.
     * @param groupId the group id
     * @param email the email
     */
    public DeleteGroupInputData(String groupId, String email) {
        this.groupId = groupId;
        this.email = email;
    }

    /**
     * Returns the group id.
     * @return the group id
     */
    public String getGroupId() {
        return this.groupId;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }
}
