package interface_adapter.view_dashboard;

import use_case.view_dashboard.ViewDashboardInputBoundary;
import use_case.view_dashboard.ViewDashboardInputData;

/**
 * The Controller for the View Dashboard use case: asks the interactor to load the logged-in user's dashboard.
 */
public class ViewDashboardController {
    private final ViewDashboardInputBoundary viewDashboardInteractor;

    /**
     * Creates a new view dashboard controller.
     * @param viewDashboardInteractor the view dashboard interactor
     */
    public ViewDashboardController(ViewDashboardInputBoundary viewDashboardInteractor) {
        this.viewDashboardInteractor = viewDashboardInteractor;
    }

    /**
     * Starts the View Dashboard use case with what the user entered.
     * @param email the email
     */
    public void execute(String email) {
        this.viewDashboardInteractor.execute(new ViewDashboardInputData(email));
    }
}
