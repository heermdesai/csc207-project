package use_case.view_dashboard;

/**
 * The input for the View Dashboard use case: the email of the logged-in user.
 */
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
