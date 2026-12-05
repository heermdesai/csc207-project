package interface_adapter.delete_group;

import interface_adapter.ViewModel;

/**
 * The view model for deleting a group from the group page.
 */
public class DeleteGroupViewModel extends ViewModel<DeleteGroupState> {

    /**
     * Creates a new delete group view model.
     */
    public DeleteGroupViewModel() {
        super("delete group");
        setState(new DeleteGroupState());
    }
}
