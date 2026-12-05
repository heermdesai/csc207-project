package interface_adapter.create_group;

/**
 * Everything the Create Group screen needs to draw itself.
 */
public class CreateGroupState {
    private String groupName = "";
    private String joinCode = "";
    private String errorMessage;

    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * Sets the group name.
     * @param groupName the new group name
     */
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    /**
     * Returns the join code.
     * @return the join code
     */
    public String getJoinCode() {
        return this.joinCode;
    }

    /**
     * Sets the join code.
     * @param joinCode the new join code
     */
    public void setJoinCode(String joinCode) {
        this.joinCode = joinCode;
    }

    /**
     * Returns the error message.
     * @return the error message
     */
    public String getErrorMessage() {
        return this.errorMessage;
    }

    /**
     * Sets the error message.
     * @param errorMessage the new error message
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}