package interface_adapter.delete_group;

/**
 * What the screen needs to know after a delete: which group went, or why it didn't.
 */
public class DeleteGroupState {
    private String deletedGroupName;
    private String errorMessage;

    /**
     * Returns the deleted group name.
     * @return the deleted group name
     */
    public String getDeletedGroupName() {
        return this.deletedGroupName;
    }

    /**
     * Sets the deleted group name.
     * @param deletedGroupName the new deleted group name
     */
    public void setDeletedGroupName(String deletedGroupName) {
        this.deletedGroupName = deletedGroupName;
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
