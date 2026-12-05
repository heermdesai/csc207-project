package use_case.delete_expense;

import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Expense;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteExpenseInteractorTest {
    private InMemoryExpenseDataAccessObject dataAccessObject;
    private FakePresenter presenter;
    private DeleteExpenseInteractor interactor;

    /** Remembers what the interactor told it, so the test can check. */
    private static class FakePresenter implements DeleteExpenseOutputBoundary {
        private DeleteExpenseOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(DeleteExpenseOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    private Expense expense(String id, String description) {
        return new Expense(id, "g1", description, "alice@mail.com", List.of("alice@mail.com", "bob@mail.com"),
                new BigDecimal("20.00"), "CAD", LocalDate.now(), new EqualSplitStrategy());
    }

    @BeforeEach
    void setUp() {
        this.dataAccessObject = new InMemoryExpenseDataAccessObject();
        this.dataAccessObject.saveExpense(expense("e1", "Dinner"));
        this.dataAccessObject.saveExpense(expense("e2", "Pizza"));
        this.presenter = new FakePresenter();
        this.interactor = new DeleteExpenseInteractor(this.dataAccessObject, this.presenter);
    }

    @Test
    void existingExpenseIsDeleted() {
        this.interactor.execute(new DeleteExpenseInputData("e1"));

        assertNull(this.presenter.errorMessage);
        assertEquals("e1", this.presenter.successData.getExpenseId());
        assertEquals("Dinner", this.presenter.successData.getDescription());
        assertEquals(1, this.dataAccessObject.getExpenses().size());
        assertNull(this.dataAccessObject.getExpense("e1"));
    }

    @Test
    void missingExpenseFailsAndNothingIsDeleted() {
        this.interactor.execute(new DeleteExpenseInputData("nope"));

        assertEquals("This expense no longer exists.", this.presenter.errorMessage);
        assertEquals(2, this.dataAccessObject.getExpenses().size());
    }

    @Test
    void deletingTwiceFailsTheSecondTime() {
        this.interactor.execute(new DeleteExpenseInputData("e2"));
        this.interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals("This expense no longer exists.", this.presenter.errorMessage);
        assertEquals(1, this.dataAccessObject.getExpenses().size());
    }


    @Test
    void deletingMiddleExpenseKeepsTheOthersInOrder() {
        this.dataAccessObject.saveExpense(expense("e3", "Taxi"));   // list is now e1, e2, e3

        this.interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals(2, this.dataAccessObject.getExpenses().size());
        assertEquals("e1", this.dataAccessObject.getExpenses().get(0).getId());
        assertEquals("e3", this.dataAccessObject.getExpenses().get(1).getId());
    }

    @Test
    void deletingLastExpenseKeepsTheOthers() {
        this.interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals(1, this.dataAccessObject.getExpenses().size());
        assertEquals("e1", this.dataAccessObject.getExpenses().get(0).getId());
    }

    @Test
    void deletingEveryExpenseLeavesAnEmptyList() {
        this.interactor.execute(new DeleteExpenseInputData("e1"));
        this.interactor.execute(new DeleteExpenseInputData("e2"));

        assertTrue(this.dataAccessObject.getExpenses().isEmpty());
        assertEquals("Pizza", this.presenter.successData.getDescription());
    }

    @Test
    void getExpensesReturnsCopy() {
        this.dataAccessObject.getExpenses().clear();   // only clears the copy

        assertEquals(2, this.dataAccessObject.getExpenses().size());
    }
}
