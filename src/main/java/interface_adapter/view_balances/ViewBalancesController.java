package interface_adapter.view_balances;

import use_case.view_balances.ViewBalancesInputBoundary;
import use_case.view_balances.ViewBalancesInputData;

/**
 * Controller for the View Balances use case.
 */
public class ViewBalancesController {

    private final ViewBalancesInputBoundary viewBalancesUseCaseInteractor;

    /**
     * Creates a new view balances controller.
     * @param viewBalancesUseCaseInteractor the view balances use case interactor
     */
    public ViewBalancesController(ViewBalancesInputBoundary viewBalancesUseCaseInteractor) {
        this.viewBalancesUseCaseInteractor = viewBalancesUseCaseInteractor;
    }

    /**
     * Executes the View Balances use case with the provided group ID.
     * @param groupId
     */
    public void execute(String groupId) {
        this.viewBalancesUseCaseInteractor.execute(new ViewBalancesInputData(groupId));
    }
}
