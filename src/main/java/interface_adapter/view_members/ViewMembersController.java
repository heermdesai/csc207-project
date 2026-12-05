package interface_adapter.view_members;

import use_case.view_members.ViewMembersInputBoundary;
import use_case.view_members.ViewMembersInputData;

/**
 * Starts the View Members use case for the logged-in user.
 */
public class ViewMembersController {
    private final ViewMembersInputBoundary viewMembersInteractor;

    /**
     * Creates a new view members controller.
     * @param viewMembersInteractor the view members interactor
     */
    public ViewMembersController(ViewMembersInputBoundary viewMembersInteractor) {
        this.viewMembersInteractor = viewMembersInteractor;
    }

    /**
     * Starts the View Members use case with what the user entered.
     * @param email the email
     */
    public void execute(String email) {
        this.viewMembersInteractor.execute(new ViewMembersInputData(email));
    }
}
