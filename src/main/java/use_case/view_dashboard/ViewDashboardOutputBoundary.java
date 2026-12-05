package use_case.view_dashboard;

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
