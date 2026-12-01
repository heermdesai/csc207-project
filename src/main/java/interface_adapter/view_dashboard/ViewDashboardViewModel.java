package interface_adapter.view_dashboard;

import interface_adapter.ViewModel;

public class ViewDashboardViewModel extends ViewModel<ViewDashboardState> {
    public static final String VIEW_NAME = "dashboard";

    public ViewDashboardViewModel() {
        super(VIEW_NAME);
        setState(new ViewDashboardState());
    }
}
