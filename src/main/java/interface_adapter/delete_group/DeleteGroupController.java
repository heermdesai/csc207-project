package interface_adapter.delete_group;

import use_case.delete_group.DeleteGroupInputBoundary;
import use_case.delete_group.DeleteGroupInputData;

/**
 * Starts the Delete Group use case for the open group.
 */
public class DeleteGroupController {
    private final DeleteGroupInputBoundary deleteGroupInteractor;

    public DeleteGroupController(DeleteGroupInputBoundary deleteGroupInteractor) {
        this.deleteGroupInteractor = deleteGroupInteractor;
    }

    public void execute(String groupId, String email) {
        deleteGroupInteractor.execute(new DeleteGroupInputData(groupId, email));
    }
}
