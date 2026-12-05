package use_case.settle_up;

import entity.BalanceCalculator;
import entity.Group;
import entity.SuggestedTransfer;
import entity.TransferSuggester;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Loads a group's balances and turns them into suggested payments.
 */
public class SuggestTransfersInteractor implements SuggestTransfersInputBoundary {

    private final SettleUpDataAccessInterface dataAccess;
    private final SettleUpOutputBoundary presenter;

    /**
     * Creates a new suggest transfers interactor.
     * @param dataAccess the storage to use
     * @param presenter the presenter
     */
    public SuggestTransfersInteractor(SettleUpDataAccessInterface dataAccess,
                                     SettleUpOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SuggestTransfersInputData inputData) {
        final String groupId = inputData.getGroupId();
        if (groupId == null || groupId.trim().isEmpty()) {
            this.presenter.prepareFailView("Please select a group.");
        }
        else {
            final Group group = this.dataAccess.getGroup(groupId);
            if (group == null) {
                this.presenter.prepareFailView("Group not found.");
            }
            else if (!isCurrentUserMember(group)) {
                this.presenter.prepareFailView("You must be a group member to settle up.");
            }
            else {
                final Map<String, BigDecimal> balances = new BalanceCalculator().calculate(
                        group.getMemberEmails(),
                        this.dataAccess.getExpenses(group.getId()),
                        this.dataAccess.getSettlements(group.getId()));
                final List<SuggestedTransfer> transfers = new TransferSuggester().suggest(balances);
                this.presenter.prepareSuccessView(SettleUpOutputData.fromSuggestedTransfers(
                        transfers, group.getBaseCurrency()));
            }
        }
    }

    private boolean isCurrentUserMember(Group group) {
        final String currentEmail = this.dataAccess.getCurrentEmail();
        return currentEmail != null && group.isMember(currentEmail);
    }
}
