package use_case.view_balances;

import entity.BalanceCalculator;
import entity.Group;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The View Balances Interactor
 */
public class ViewBalancesInteractor implements ViewBalancesInputBoundary {

    private final ViewBalancesDataAccessInterface dataAccess;
    private final ViewBalancesOutputBoundary presenter;

    /**
     * Creates a new view balances interactor.
     * @param dataAccess the storage to use
     * @param presenter the presenter
     */
    public ViewBalancesInteractor(ViewBalancesDataAccessInterface dataAccess,
                                  ViewBalancesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewBalancesInputData inputData) {
        if (inputData.getGroupId() == null || inputData.getGroupId().trim().isEmpty()) {
            this.presenter.prepareFailView("Please select a group.");
        }
        else {
            final Group group = this.dataAccess.getGroup(inputData.getGroupId());
            if (group == null) {
                this.presenter.prepareFailView("Group not found.");
            }
            else {
                showBalances(group);
            }
        }
    }

    /**
     * Calculates and shows the group's balances, if the logged-in user is a member.
     * @param group the group whose balances to show
     */
    private void showBalances(Group group) {
        final String currentEmail = this.dataAccess.getCurrentEmail();
        if (currentEmail == null || !group.isMember(currentEmail)) {
            this.presenter.prepareFailView("You must be a group member to view its balances.");
        }
        else {
            final Map<String, BigDecimal> calculated = new BalanceCalculator().calculate(
                    group.getMemberEmails(),
                    this.dataAccess.getExpenses(group.getId()),
                    this.dataAccess.getSettlements(group.getId()));

            final List<ViewBalancesOutputData.BalanceRow> rows = new ArrayList<>();
            boolean allSettledUp = true;
            for (Map.Entry<String, BigDecimal> entry : calculated.entrySet()) {
                rows.add(new ViewBalancesOutputData.BalanceRow(
                        entry.getKey(),
                        entry.getValue(),
                        group.getBaseCurrency()));
                if (entry.getValue().signum() != 0) {
                    allSettledUp = false;
                }
            }
            this.presenter.prepareSuccessView(new ViewBalancesOutputData(rows, allSettledUp));
        }
    }
}
