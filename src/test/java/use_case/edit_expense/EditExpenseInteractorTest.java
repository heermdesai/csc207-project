package use_case.edit_expense;

import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EditExpenseInteractorTest {
    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";
    private static final String CHEN = "chen@mail.com";
    private static final LocalDate DATE = LocalDate.of(2026, 11, 1);

    private InMemoryExpenseDataAccessObject dataAccessObject;
    private FakePresenter presenter;
    private EditExpenseInteractor interactor;

    /** Remembers what the interactor told it, so the test can check. */
    private static class FakePresenter implements EditExpenseOutputBoundary {
        private EditExpenseOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(EditExpenseOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        dataAccessObject = new InMemoryExpenseDataAccessObject();
        Group group = new Group("g1", "Roommates", "ABC123", "CAD", ALICE);
        group.addMember(BOB);
        group.addMember(CHEN);
        dataAccessObject.addGroup(group);
        dataAccessObject.saveExpense(new Expense("e1", "g1", "Dinner", ALICE, List.of(ALICE, BOB),
                new BigDecimal("20.00"), "CAD", DATE, new EqualSplitStrategy()));

        presenter = new FakePresenter();
        interactor = new EditExpenseInteractor(dataAccessObject, presenter, new EqualSplitStrategy());
    }

    private void edit(String id, String description, String amount, String payer, List<String> participants) {
        interactor.execute(new EditExpenseInputData(id, description, amount, payer, participants));
    }

    @Test
    void validEditReplacesTheExpense() {
        edit("e1", "Dinner and dessert", "30", BOB, List.of(ALICE, BOB, CHEN));

        assertNull(presenter.errorMessage);
        Expense saved = dataAccessObject.getExpense("e1");
        assertEquals("Dinner and dessert", saved.getDescription());
        assertEquals(new BigDecimal("30.00"), saved.getAmount());
        assertEquals(BOB, saved.getPayerEmail());
        assertEquals(new BigDecimal("10.00"), presenter.successData.getShares().get(CHEN));
        assertEquals(1, dataAccessObject.getExpenses().size());
    }

    @Test
    void editKeepsIdGroupCurrencyAndDate() {
        edit("e1", "Dinner", "30", ALICE, List.of(ALICE, BOB));

        Expense saved = dataAccessObject.getExpense("e1");
        assertEquals("e1", saved.getId());
        assertEquals("g1", saved.getGroupId());
        assertEquals("CAD", saved.getCurrency());
        assertEquals(DATE, saved.getDate());
    }

    @Test
    void invalidAmountLeavesOriginalUnchanged() {
        edit("e1", "Dinner", "abc", ALICE, List.of(ALICE, BOB));

        assertEquals("Amount must be a number.", presenter.errorMessage);
        assertEquals(new BigDecimal("20.00"), dataAccessObject.getExpense("e1").getAmount());
    }

    @Test
    void emptyDescriptionLeavesOriginalUnchanged() {
        edit("e1", "  ", "30", ALICE, List.of(ALICE, BOB));

        assertEquals("Description cannot be empty.", presenter.errorMessage);
        assertEquals("Dinner", dataAccessObject.getExpense("e1").getDescription());
    }

    @Test
    void nonMemberIsRejected() {
        edit("e1", "Dinner", "30", ALICE, List.of(ALICE, "mallory@mail.com"));

        assertEquals("mallory@mail.com is not a member of this group.", presenter.errorMessage);
    }

    @Test
    void missingExpenseFails() {
        edit("nope", "Dinner", "30", ALICE, List.of(ALICE));

        assertEquals("This expense no longer exists.", presenter.errorMessage);
    }
}
