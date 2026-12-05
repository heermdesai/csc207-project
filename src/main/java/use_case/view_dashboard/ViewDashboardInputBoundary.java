package use_case.view_dashboard;

/**
 * The Input Boundary for the View Dashboard use case.
 */
public interface ViewDashboardInputBoundary {
    /**
     * Runs the View Dashboard use case.
     * @param inputData what the user entered
     */
    void execute(ViewDashboardInputData inputData);
}
