package interface_adapter.view_dashboard;

import interface_adapter.ViewModel;

/**
 * The View Model for the home dashboard (balances per group and recent expenses).
 */
public class ViewDashboardViewModel extends ViewModel<ViewDashboardState> {
    public static final String VIEW_NAME = "dashboard";

    /**
     * Creates a new view dashboard view model.
     */
    public ViewDashboardViewModel() {
        super(VIEW_NAME);
        setState(new ViewDashboardState());
    }
}
