package use_case.view_dashboard;

/**
 * The Output Boundary for the View Dashboard use case.
 */
public interface ViewDashboardOutputBoundary {
    /**
     * Shows the result of a successful View Dashboard.
     * @param outputData the result to show
     */
    void prepareSuccessView(ViewDashboardOutputData outputData);

    /**
     * Shows why View Dashboard failed.
     * @param errorMessage the message to show
     */
    void prepareFailView(String errorMessage);
}
