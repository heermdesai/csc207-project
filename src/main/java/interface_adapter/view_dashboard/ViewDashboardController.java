package interface_adapter.view_dashboard;

import use_case.view_dashboard.ViewDashboardInputBoundary;
import use_case.view_dashboard.ViewDashboardInputData;

public class ViewDashboardController {
    private final ViewDashboardInputBoundary viewDashboardInteractor;

    public ViewDashboardController(ViewDashboardInputBoundary viewDashboardInteractor) {
        this.viewDashboardInteractor = viewDashboardInteractor;
    }

    public void execute(String email) {
        viewDashboardInteractor.execute(new ViewDashboardInputData(email));
    }
}
