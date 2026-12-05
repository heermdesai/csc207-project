package interface_adapter.logout;

import use_case.logout.LogoutInputBoundary;

/**
 * The Controller for the Logout use case: passes the user's request to the interactor.
 */
public class LogoutController {

    private final LogoutInputBoundary logoutInteractor;

    /**
     * Creates a new logout controller.
     * @param logoutInteractor the logout interactor
     */
    public LogoutController(LogoutInputBoundary logoutInteractor) {
        this.logoutInteractor = logoutInteractor;
    }

    /**
     * Starts the Logout use case with what the user entered.
     */
    public void execute() {
        this.logoutInteractor.execute();
    }
}
