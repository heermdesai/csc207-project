package interface_adapter.delete_group;

/**
 * What the screen needs to know after a delete: which group went, or why it didn't.
 */
public class DeleteGroupState {
    private String deletedGroupName;
    private String errorMessage;

    public String getDeletedGroupName() {
        return deletedGroupName;
    }

    public void setDeletedGroupName(String deletedGroupName) {
        this.deletedGroupName = deletedGroupName;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
