package use_case.settle_up;

import entity.BalanceCalculator;
import entity.Group;
import entity.Settlement;
import entity.SuggestedTransfer;
import entity.TransferSuggester;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Records a suggested payment after checking it is still needed.
 */
public class RecordSettlementInteractor implements RecordSettlementInputBoundary {

    private static final String STALE_PAYMENT_ERROR =
            "That payment is no longer suggested. Please refresh the suggestions.";

    private final SettleUpDataAccessInterface dataAccess;
    private final SettleUpOutputBoundary presenter;

    public RecordSettlementInteractor(SettleUpDataAccessInterface dataAccess,
                                      SettleUpOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RecordSettlementInputData inputData) {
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
        String currentEmail = dataAccess.getCurrentEmail();
        if (currentEmail == null || !group.isMember(currentEmail)) {
            presenter.prepareFailView("You must be a group member to settle up.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(inputData.getAmount());
        }
        catch (NumberFormatException | NullPointerException exception) {
            presenter.prepareFailView("Payment amount must be a number.");
            return;
        }
        if (amount.signum() <= 0) {
            presenter.prepareFailView("Payment amount must be greater than zero.");
            return;
        }

        List<SuggestedTransfer> transfers = getSuggestions(group);
        if (!isCurrentSuggestion(transfers, inputData, amount)) {
            presenter.prepareFailView(STALE_PAYMENT_ERROR);
            return;
        }

        Settlement settlement = new Settlement(UUID.randomUUID().toString(), group.getId(),
                inputData.getFromEmail(), inputData.getToEmail(), amount, LocalDate.now());
        dataAccess.saveSettlement(settlement);
        presenter.prepareSuccessView(SettleUpOutputData.fromSuggestedTransfers(
                getSuggestions(group), group.getBaseCurrency()));
    }

    private List<SuggestedTransfer> getSuggestions(Group group) {
        Map<String, BigDecimal> balances = new BalanceCalculator().calculate(
                group.getMemberEmails(),
                dataAccess.getExpenses(group.getId()),
                dataAccess.getSettlements(group.getId()));
        return new TransferSuggester().suggest(balances);
    }

    private boolean isCurrentSuggestion(List<SuggestedTransfer> transfers,
                                        RecordSettlementInputData inputData,
                                        BigDecimal amount) {
        for (SuggestedTransfer transfer : transfers) {
            if (transfer.getFromEmail().equals(inputData.getFromEmail())
                    && transfer.getToEmail().equals(inputData.getToEmail())
                    && transfer.getAmount().compareTo(amount) == 0) {
                return true;
            }
        }
        return false;
    }
}
