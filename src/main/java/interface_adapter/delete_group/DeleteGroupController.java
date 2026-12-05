package interface_adapter.delete_group;

import use_case.delete_group.DeleteGroupInputBoundary;
import use_case.delete_group.DeleteGroupInputData;

/**
 * Starts the Delete Group use case for the open group.
 */
public class DeleteGroupController {
    private final DeleteGroupInputBoundary deleteGroupInteractor;

    /**
     * Creates a new delete group controller.
     * @param deleteGroupInteractor the delete group interactor
     */
    public DeleteGroupController(DeleteGroupInputBoundary deleteGroupInteractor) {
        this.deleteGroupInteractor = deleteGroupInteractor;
    }

    /**
     * Starts the Delete Group use case with what the user entered.
     * @param groupId the group id
     * @param email the email
     */
    public void execute(String groupId, String email) {
        this.deleteGroupInteractor.execute(new DeleteGroupInputData(groupId, email));
    }
}
