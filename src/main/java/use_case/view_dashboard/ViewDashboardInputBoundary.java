package use_case.view_dashboard;

public interface ViewDashboardInputBoundary {
    /**
     * Runs the View Dashboard use case.
     * @param inputData what the user entered
     */
    void execute(ViewDashboardInputData inputData);
}
