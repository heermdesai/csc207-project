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

    /**
     * Creates a new record settlement interactor.
     * @param dataAccess the storage to use
     * @param presenter the presenter
     */
    public RecordSettlementInteractor(SettleUpDataAccessInterface dataAccess,
                                      SettleUpOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RecordSettlementInputData inputData) {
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
                recordPayment(group, inputData);
            }
        }
    }

    /**
     * Checks the payment amount and saves the payment if it is still a suggested one.
     * @param group the group the payment belongs to
     * @param inputData the payment the user marked as paid
     */
    private void recordPayment(Group group, RecordSettlementInputData inputData) {
        final BigDecimal amount = parseAmount(inputData.getAmount());
        if (amount == null) {
            this.presenter.prepareFailView("Payment amount must be a number.");
        }
        else if (amount.signum() <= 0) {
            this.presenter.prepareFailView("Payment amount must be greater than zero.");
        }
        else if (!isCurrentSuggestion(getSuggestions(group), inputData, amount)) {
            this.presenter.prepareFailView(STALE_PAYMENT_ERROR);
        }
        else {
            final Settlement settlement = new Settlement(UUID.randomUUID().toString(), group.getId(),
                    inputData.getFromEmail(), inputData.getToEmail(), amount, LocalDate.now());
            this.dataAccess.saveSettlement(settlement);
            this.presenter.prepareSuccessView(SettleUpOutputData.fromSuggestedTransfers(
                    getSuggestions(group), group.getBaseCurrency()));
        }
    }

    /**
     * Reads a payment amount.
     * @param text the amount as typed
     * @return the amount, or null if it isn't a number
     */
    private static BigDecimal parseAmount(String text) {
        BigDecimal amount = null;
        try {
            amount = new BigDecimal(text);
        }
        catch (NumberFormatException | NullPointerException exception) {
            // Not a number: leave the amount empty
            amount = null;
        }
        return amount;
    }

    /**
     * Checks whether the logged-in user belongs to the group.
     * @param group the group to check
     * @return true if the logged-in user is a member
     */
    private boolean isCurrentUserMember(Group group) {
        final String currentEmail = this.dataAccess.getCurrentEmail();
        return currentEmail != null && group.isMember(currentEmail);
    }

    private List<SuggestedTransfer> getSuggestions(Group group) {
        final Map<String, BigDecimal> balances = new BalanceCalculator().calculate(
                group.getMemberEmails(),
                this.dataAccess.getExpenses(group.getId()),
                this.dataAccess.getSettlements(group.getId()));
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
