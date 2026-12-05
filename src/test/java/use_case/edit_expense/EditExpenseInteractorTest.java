package use_case.edit_expense;

import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.FakeExchangeRates;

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
    private FakeExchangeRates exchangeRates;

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
        exchangeRates = new FakeExchangeRates();
        interactor = new EditExpenseInteractor(dataAccessObject, presenter, new EqualSplitStrategy(), exchangeRates);
    }

    private void edit(String id, String description, String amount, String payer, List<String> participants) {
        interactor.execute(new EditExpenseInputData(id, description, amount, "CAD", payer, participants));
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

    // ---- Foreign currency ----

    private void editInCurrency(String id, String amount, String currency) {
        interactor.execute(new EditExpenseInputData(id, "Dinner", amount, currency, ALICE, List.of(ALICE, BOB)));
    }

    @Test
    void changingToForeignCurrencyConverts() {
        exchangeRates.setRate("1.5");
        editInCurrency("e1", "40", "EUR");

        // 40 EUR x 1.5 = 60.00 CAD
        assertNull(presenter.errorMessage);
        assertEquals(new BigDecimal("60.00"), dataAccessObject.getExpense("e1").getAmount());
        assertEquals("EUR", dataAccessObject.getExpense("e1").getOriginalCurrency());
        assertEquals(new BigDecimal("40.00"), presenter.successData.getOriginalAmount());
    }

    @Test
    void sameForeignCurrencyKeepsTheOldRate() {
        dataAccessObject.saveExpense(new Expense("e2", "g1", "Hotel", ALICE, List.of(ALICE, BOB),
                new BigDecimal("150.00"), "CAD", DATE, new EqualSplitStrategy(),
                new BigDecimal("100.00"), "EUR", new BigDecimal("1.5")));
        exchangeRates.setRate("2.0");   // today's rate is different, but it shouldn't be used

        editInCurrency("e2", "120", "EUR");

        assertEquals(0, exchangeRates.getCalls());
        assertEquals(new BigDecimal("180.00"), dataAccessObject.getExpense("e2").getAmount());
    }

    @Test
    void changingBackToGroupCurrencyUsesRateOne() {
        dataAccessObject.saveExpense(new Expense("e2", "g1", "Hotel", ALICE, List.of(ALICE, BOB),
                new BigDecimal("150.00"), "CAD", DATE, new EqualSplitStrategy(),
                new BigDecimal("100.00"), "EUR", new BigDecimal("1.5")));

        editInCurrency("e2", "100", "CAD");

        assertEquals(0, exchangeRates.getCalls());
        assertEquals(new BigDecimal("100.00"), dataAccessObject.getExpense("e2").getAmount());
        assertEquals(BigDecimal.ONE, dataAccessObject.getExpense("e2").getExchangeRate());
    }

    @Test
    void apiFailureLeavesExpenseUnchanged() {
        exchangeRates.setFail(true);
        editInCurrency("e1", "40", "EUR");

        assertEquals("Couldn't get the exchange rate. Check your internet connection.", presenter.errorMessage);
        assertEquals(new BigDecimal("20.00"), dataAccessObject.getExpense("e1").getAmount());
        assertEquals("CAD", dataAccessObject.getExpense("e1").getOriginalCurrency());
    }

    @Test
    void amountTooSmallAfterConvertingIsRejected() {
        exchangeRates.setRate("0.0093");
        editInCurrency("e1", "0.01", "JPY");

        assertEquals("Amount is too small after converting to CAD.", presenter.errorMessage);
        assertEquals(new BigDecimal("20.00"), dataAccessObject.getExpense("e1").getAmount());
    }
}
