package use_case.view_dashboard;

public class ViewDashboardInputData {
    private final String email;

    /**
     * Creates a new view dashboard input data.
     * @param email the email
     */
    public ViewDashboardInputData(String email) {
        this.email = email;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }
}
