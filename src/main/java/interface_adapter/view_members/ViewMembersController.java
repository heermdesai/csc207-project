package interface_adapter.view_members;

import use_case.view_members.ViewMembersInputBoundary;
import use_case.view_members.ViewMembersInputData;

/**
 * Starts the View Members use case for the logged-in user.
 */
public class ViewMembersController {
    private final ViewMembersInputBoundary viewMembersInteractor;

    public ViewMembersController(ViewMembersInputBoundary viewMembersInteractor) {
        this.viewMembersInteractor = viewMembersInteractor;
    }

    public void execute(String email) {
        viewMembersInteractor.execute(new ViewMembersInputData(email));
    }
}
