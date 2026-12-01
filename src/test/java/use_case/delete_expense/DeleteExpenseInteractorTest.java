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
            successData = outputData;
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
        dataAccessObject = new InMemoryExpenseDataAccessObject();
        dataAccessObject.saveExpense(expense("e1", "Dinner"));
        dataAccessObject.saveExpense(expense("e2", "Pizza"));
        presenter = new FakePresenter();
        interactor = new DeleteExpenseInteractor(dataAccessObject, presenter);
    }

    @Test
    void existingExpenseIsDeleted() {
        interactor.execute(new DeleteExpenseInputData("e1"));

        assertNull(presenter.errorMessage);
        assertEquals("e1", presenter.successData.getExpenseId());
        assertEquals("Dinner", presenter.successData.getDescription());
        assertEquals(1, dataAccessObject.getExpenses().size());
        assertNull(dataAccessObject.getExpense("e1"));
    }

    @Test
    void missingExpenseFailsAndNothingIsDeleted() {
        interactor.execute(new DeleteExpenseInputData("nope"));

        assertEquals("This expense no longer exists.", presenter.errorMessage);
        assertEquals(2, dataAccessObject.getExpenses().size());
    }

    @Test
    void deletingTwiceFailsTheSecondTime() {
        interactor.execute(new DeleteExpenseInputData("e2"));
        interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals("This expense no longer exists.", presenter.errorMessage);
        assertEquals(1, dataAccessObject.getExpenses().size());
    }


    @Test
    void deletingMiddleExpenseKeepsTheOthersInOrder() {
        dataAccessObject.saveExpense(expense("e3", "Taxi"));   // list is now e1, e2, e3

        interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals(2, dataAccessObject.getExpenses().size());
        assertEquals("e1", dataAccessObject.getExpenses().get(0).getId());
        assertEquals("e3", dataAccessObject.getExpenses().get(1).getId());
    }

    @Test
    void deletingLastExpenseKeepsTheOthers() {
        interactor.execute(new DeleteExpenseInputData("e2"));

        assertEquals(1, dataAccessObject.getExpenses().size());
        assertEquals("e1", dataAccessObject.getExpenses().get(0).getId());
    }

    @Test
    void deletingEveryExpenseLeavesAnEmptyList() {
        interactor.execute(new DeleteExpenseInputData("e1"));
        interactor.execute(new DeleteExpenseInputData("e2"));

        assertTrue(dataAccessObject.getExpenses().isEmpty());
        assertEquals("Pizza", presenter.successData.getDescription());
    }

    @Test
    void getExpensesReturnsACopy() {
        dataAccessObject.getExpenses().clear();   // only clears the copy

        assertEquals(2, dataAccessObject.getExpenses().size());
    }
}
