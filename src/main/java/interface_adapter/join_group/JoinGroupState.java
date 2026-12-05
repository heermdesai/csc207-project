package interface_adapter.join_group;

/**
 * Everything the Join Group screen needs to draw itself.
 */
public class JoinGroupState {
    private String groupName = "";
    private String successMessage = "";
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
     * Returns the success message.
     * @return the success message
     */
    public String getSuccessMessage() {
        return this.successMessage;
    }

    /**
     * Sets the success message.
     * @param successMessage the new success message
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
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