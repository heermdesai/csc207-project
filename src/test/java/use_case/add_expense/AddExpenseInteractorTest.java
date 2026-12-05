package use_case.add_expense;

import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.FakeExchangeRates;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AddExpenseInteractorTest {
    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";
    private static final String CHEN = "chen@mail.com";

    private InMemoryExpenseDataAccessObject dataAccessObject;
    private FakePresenter presenter;
    private AddExpenseInteractor interactor;
    private FakeExchangeRates exchangeRates;

    /** Remembers what the interactor told it, so the test can check. */
    private static class FakePresenter implements AddExpenseOutputBoundary {
        private AddExpenseOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(AddExpenseOutputData outputData) {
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

        presenter = new FakePresenter();
        exchangeRates = new FakeExchangeRates();
        interactor = new AddExpenseInteractor(dataAccessObject, presenter, new EqualSplitStrategy(), exchangeRates);
    }

    private void addExpense(String description, String amount, String payer, List<String> participants) {
        interactor.execute(new AddExpenseInputData("g1", description, amount, "CAD", payer, participants));
    }

    @Test
    void validExpenseIsSavedAndSplitEqually() {
        addExpense("Dinner", "60", ALICE, List.of(ALICE, BOB, CHEN));

        assertNull(presenter.errorMessage);
        assertEquals(new BigDecimal("60.00"), presenter.successData.getAmount());
        assertEquals(new BigDecimal("20.00"), presenter.successData.getShares().get(BOB));
        assertEquals(1, dataAccessObject.getExpenses().size());
    }

    @Test
    void leftoverCentGoesToFirstPerson() {
        addExpense("Pizza", "10", BOB, List.of(ALICE, BOB, CHEN));

        assertEquals(new BigDecimal("3.34"), presenter.successData.getShares().get(ALICE));
        assertEquals(new BigDecimal("3.33"), presenter.successData.getShares().get(BOB));
        assertEquals(new BigDecimal("3.33"), presenter.successData.getShares().get(CHEN));
    }

    @Test
    void emptyDescriptionFails() {
        addExpense("  ", "10", ALICE, List.of(ALICE));
        assertEquals("Description cannot be empty.", presenter.errorMessage);
    }

    @Test
    void emptyAmountFails() {
        addExpense("Dinner", "", ALICE, List.of(ALICE));
        assertEquals("Amount cannot be empty.", presenter.errorMessage);
    }

    @Test
    void amountThatIsNotANumberFails() {
        addExpense("Dinner", "ten", ALICE, List.of(ALICE));
        assertEquals("Amount must be a number.", presenter.errorMessage);
    }

    @Test
    void zeroOrNegativeAmountFails() {
        addExpense("Dinner", "0", ALICE, List.of(ALICE));
        assertEquals("Amount must be greater than zero.", presenter.errorMessage);

        addExpense("Dinner", "-5", ALICE, List.of(ALICE));
        assertEquals("Amount must be greater than zero.", presenter.errorMessage);
    }

    @Test
    void noPayerFails() {
        addExpense("Dinner", "10", null, List.of(ALICE));
        assertEquals("Please choose who paid.", presenter.errorMessage);
    }

    @Test
    void noParticipantsFails() {
        addExpense("Dinner", "10", ALICE, List.of());
        assertEquals("Please choose at least one person involved.", presenter.errorMessage);
    }

    @Test
    void nonMemberIsRejectedAndNothingIsSaved() {
        addExpense("Dinner", "10", "mallory@mail.com", List.of(ALICE));
        assertEquals("mallory@mail.com is not a member of this group.", presenter.errorMessage);

        addExpense("Dinner", "10", ALICE, List.of(ALICE, "mallory@mail.com"));
        assertEquals("mallory@mail.com is not a member of this group.", presenter.errorMessage);

        assertTrue(dataAccessObject.getExpenses().isEmpty());
    }

    @Test
    void unknownGroupFails() {
        interactor.execute(new AddExpenseInputData("nope", "Dinner", "10", "CAD", ALICE, List.of(ALICE)));
        assertEquals("Group not found.", presenter.errorMessage);
    }

    // ---- Foreign currency ----

    private void addInCurrency(String description, String amount, String currency) {
        interactor.execute(new AddExpenseInputData("g1", description, amount, currency, ALICE,
                List.of(ALICE, BOB, CHEN)));
    }

    @Test
    void foreignCurrencyIsConvertedToGroupCurrency() {
        exchangeRates.setRate("1.5");
        addInCurrency("Dinner in Paris", "50", "EUR");

        // 50 EUR x 1.5 = 75.00 CAD, split three ways
        assertNull(presenter.errorMessage);
        assertEquals(new BigDecimal("75.00"), presenter.successData.getAmount());
        assertEquals("CAD", presenter.successData.getCurrency());
        assertEquals(new BigDecimal("25.00"), presenter.successData.getShares().get(BOB));

        // The original amount is kept too
        assertEquals(new BigDecimal("50.00"), presenter.successData.getOriginalAmount());
        assertEquals("EUR", presenter.successData.getOriginalCurrency());
        Expense saved = dataAccessObject.getExpenses().get(0);
        assertEquals(new BigDecimal("1.5"), saved.getExchangeRate());
    }

    @Test
    void convertedAmountIsRoundedToCents() {
        exchangeRates.setRate("1.4627");
        addInCurrency("Taxi", "10", "EUR");
        assertEquals(new BigDecimal("14.63"), presenter.successData.getAmount());
    }

    @Test
    void groupCurrencyDoesNotCallTheApi() {
        addInCurrency("Groceries", "30", "CAD");

        assertEquals(0, exchangeRates.getCalls());
        assertEquals(new BigDecimal("30.00"), presenter.successData.getAmount());
        assertEquals(BigDecimal.ONE, dataAccessObject.getExpenses().get(0).getExchangeRate());
    }

    @Test
    void noCurrencyChosenMeansGroupCurrency() {
        addInCurrency("Groceries", "30", null);

        assertEquals(0, exchangeRates.getCalls());
        assertEquals("CAD", presenter.successData.getOriginalCurrency());
    }

    @Test
    void apiFailureShowsErrorAndSavesNothing() {
        exchangeRates.setFail(true);
        addInCurrency("Dinner in Paris", "50", "EUR");

        assertEquals("Couldn't get the exchange rate. Check your internet connection.", presenter.errorMessage);
        assertTrue(dataAccessObject.getExpenses().isEmpty());
    }

    @Test
    void badAmountIsCaughtBeforeCallingTheApi() {
        addInCurrency("Dinner in Paris", "abc", "EUR");

        assertEquals("Amount must be a number.", presenter.errorMessage);
        assertEquals(0, exchangeRates.getCalls());
    }

    @Test
    void amountTooSmallAfterConvertingIsRejected() {
        exchangeRates.setRate("0.0093");   // like JPY to CAD
        addInCurrency("Candy", "0.01", "JPY");

        assertEquals("Amount is too small after converting to CAD.", presenter.errorMessage);
        assertTrue(dataAccessObject.getExpenses().isEmpty());
    }
}
