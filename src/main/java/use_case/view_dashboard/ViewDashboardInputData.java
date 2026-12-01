package use_case.view_dashboard;

public class ViewDashboardInputData {
    private final String email;

    public ViewDashboardInputData(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
