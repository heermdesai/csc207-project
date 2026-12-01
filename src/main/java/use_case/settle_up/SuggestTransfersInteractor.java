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

    public SuggestTransfersInteractor(SettleUpDataAccessInterface dataAccess,
                                     SettleUpOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SuggestTransfersInputData inputData) {
        String groupId = inputData.getGroupId();
        if (groupId == null || groupId.trim().isEmpty()) {
            presenter.prepareFailView("Please select a group.");
            return;
        }

        Group group = dataAccess.getGroup(groupId);
        if (group == null) {
            presenter.prepareFailView("Group not found.");
            return;
        }
        if (!isCurrentUserMember(group)) {
            presenter.prepareFailView("You must be a group member to settle up.");
            return;
        }

        Map<String, BigDecimal> balances = new BalanceCalculator().calculate(
                group.getMemberEmails(),
                dataAccess.getExpenses(group.getId()),
                dataAccess.getSettlements(group.getId()));
        List<SuggestedTransfer> transfers = new TransferSuggester().suggest(balances);
        presenter.prepareSuccessView(SettleUpOutputData.fromSuggestedTransfers(
                transfers, group.getBaseCurrency()));
    }

    private boolean isCurrentUserMember(Group group) {
        String currentEmail = dataAccess.getCurrentEmail();
        return currentEmail != null && group.isMember(currentEmail);
    }
}
