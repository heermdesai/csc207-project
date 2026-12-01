package use_case.settle_up;

import entity.Expense;
import entity.Group;
import entity.Settlement;
import entity.SuggestedTransfer;
import entity.EqualSplitStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettleUpInteractorTest {

    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";

    private FakeStorage storage;
    private FakePresenter presenter;

    private static class FakeStorage implements SettleUpDataAccessInterface {
        private final Group group = new Group("g1", "Roommates", "ABC123", "CAD", ALICE);
        private final List<Expense> expenses = new ArrayList<>();
        private final List<Settlement> settlements = new ArrayList<>();
        private String currentEmail = ALICE;

        FakeStorage() {
            group.addMember(BOB);
        }

        @Override
        public Group getGroup(String groupId) {
            return group.getId().equals(groupId) ? group : null;
        }

        @Override
        public List<Expense> getExpenses(String groupId) {
            return expenses;
        }

        @Override
        public List<Settlement> getSettlements(String groupId) {
            return settlements;
        }

        @Override
        public String getCurrentEmail() {
            return currentEmail;
        }

        @Override
        public void saveSettlement(Settlement settlement) {
            settlements.add(settlement);
        }
    }

    private static class FakePresenter implements SettleUpOutputBoundary {
        private SettleUpOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(SettleUpOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        storage = new FakeStorage();
        presenter = new FakePresenter();
        storage.expenses.add(new Expense("e1", "g1", "Groceries", ALICE, List.of(ALICE, BOB),
                new BigDecimal("30.00"), "CAD", LocalDate.of(2026, 1, 1), new EqualSplitStrategy()));
    }

    @Test
    void showsThePaymentNeededToSettleUp() {
        new SuggestTransfersInteractor(storage, presenter)
                .execute(new SuggestTransfersInputData("g1"));

        assertNull(presenter.errorMessage);
        assertEquals(1, presenter.successData.getTransfers().size());
        SuggestedTransfer transfer = presenter.successData.getTransfers().get(0);
        assertEquals(BOB, transfer.getFromEmail());
        assertEquals(ALICE, transfer.getToEmail());
        assertEquals(0, new BigDecimal("15.00").compareTo(transfer.getAmount()));
    }

    @Test
    void recordingPaymentSavesItAndRefreshesSuggestions() {
        new RecordSettlementInteractor(storage, presenter).execute(
                new RecordSettlementInputData("g1", BOB, ALICE, "15.00"));

        assertNull(presenter.errorMessage);
        assertEquals(1, storage.settlements.size());
        assertTrue(presenter.successData.isNothingToSettle());
    }

    @Test
    void alreadyRecordedPaymentIsNotSavedAgain() {
        RecordSettlementInteractor interactor = new RecordSettlementInteractor(storage, presenter);
        RecordSettlementInputData payment = new RecordSettlementInputData("g1", BOB, ALICE, "15.00");
        interactor.execute(payment);
        interactor.execute(payment);

        assertEquals("That payment is no longer suggested. Please refresh the suggestions.",
                presenter.errorMessage);
        assertEquals(1, storage.settlements.size());
    }

    @Test
    void nonMemberCannotRecordPayment() {
        storage.currentEmail = "stranger@mail.com";
        new RecordSettlementInteractor(storage, presenter).execute(
                new RecordSettlementInputData("g1", BOB, ALICE, "15.00"));

        assertEquals("You must be a group member to settle up.", presenter.errorMessage);
        assertNull(presenter.successData);
        assertTrue(storage.settlements.isEmpty());
    }
}
