package use_case.settle_up;

import entity.Expense;
import entity.Group;
import entity.Settlement;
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
            this.group.addMember(BOB);
        }

        @Override
        public Group getGroup(String groupId) {
            Group found = null;
            if (this.group.getId().equals(groupId)) {
                found = this.group;
            }
            return found;
        }

        @Override
        public List<Expense> getExpenses(String groupId) {
            return this.expenses;
        }

        @Override
        public List<Settlement> getSettlements(String groupId) {
            return this.settlements;
        }

        @Override
        public String getCurrentEmail() {
            return this.currentEmail;
        }

        @Override
        public void saveSettlement(Settlement settlement) {
            this.settlements.add(settlement);
        }
    }

    private static class FakePresenter implements SettleUpOutputBoundary {
        private SettleUpOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(SettleUpOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        this.storage = new FakeStorage();
        this.presenter = new FakePresenter();
        this.storage.expenses.add(new Expense("e1", "g1", "Groceries", ALICE, List.of(ALICE, BOB),
                new BigDecimal("30.00"), "CAD", LocalDate.of(2026, 1, 1), new EqualSplitStrategy()));
    }

    @Test
    void showsThePaymentNeededToSettleUp() {
        new SuggestTransfersInteractor(this.storage, this.presenter)
                .execute(new SuggestTransfersInputData("g1"));

        assertNull(this.presenter.errorMessage);
        assertEquals(1, this.presenter.successData.getTransfers().size());
        final SettleUpOutputData.TransferRow transfer = this.presenter.successData.getTransfers().get(0);
        assertEquals(BOB, transfer.getFromEmail());
        assertEquals(ALICE, transfer.getToEmail());
        assertEquals(0, new BigDecimal("15.00").compareTo(transfer.getAmount()));
    }

    @Test
    void recordingPaymentSavesItAndRefreshesSuggestions() {
        new RecordSettlementInteractor(this.storage, this.presenter).execute(
                new RecordSettlementInputData("g1", BOB, ALICE, "15.00"));

        assertNull(this.presenter.errorMessage);
        assertEquals(1, this.storage.settlements.size());
        assertTrue(this.presenter.successData.isNothingToSettle());
    }

    @Test
    void alreadyRecordedPaymentIsNotSavedAgain() {
        final RecordSettlementInteractor interactor = new RecordSettlementInteractor(this.storage, this.presenter);
        final RecordSettlementInputData payment = new RecordSettlementInputData("g1", BOB, ALICE, "15.00");
        interactor.execute(payment);
        interactor.execute(payment);

        assertEquals("That payment is no longer suggested. Please refresh the suggestions.",
                this.presenter.errorMessage);
        assertEquals(1, this.storage.settlements.size());
    }

    @Test
    void nonMemberCannotRecordPayment() {
        this.storage.currentEmail = "stranger@mail.com";
        new RecordSettlementInteractor(this.storage, this.presenter).execute(
                new RecordSettlementInputData("g1", BOB, ALICE, "15.00"));

        assertEquals("You must be a group member to settle up.", this.presenter.errorMessage);
        assertNull(this.presenter.successData);
        assertTrue(this.storage.settlements.isEmpty());
    }
}
