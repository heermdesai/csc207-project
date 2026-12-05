package use_case.load_expenses;

import entity.EqualSplitStrategy;
import entity.Expense;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadExpensesInteractorTest {

    /** A simple stand-in for storage that holds a list of expenses. */
    private static class FakeStorage implements LoadExpensesDataAccessInterface {
        private final List<Expense> expenses = new ArrayList<>();

        @Override
        public List<Expense> getExpenses(String groupId) {
            final List<Expense> groupExpenses = new ArrayList<>();
            for (Expense expense : this.expenses) {
                if (expense.getGroupId().equals(groupId)) {
                    groupExpenses.add(expense);
                }
            }
            return groupExpenses;
        }
    }

    /** Remembers what the interactor told it, so the test can check. */
    private static class FakePresenter implements LoadExpensesOutputBoundary {
        private LoadExpensesOutputData outputData;

        @Override
        public void prepareSuccessView(LoadExpensesOutputData outputData) {
            this.outputData = outputData;
        }
    }

    private Expense expense(String id, String groupId, String description, String amount) {
        return new Expense(id, groupId, description, "alice@mail.com", List.of("alice@mail.com", "bob@mail.com"),
                new BigDecimal(amount), "CAD", LocalDate.now(), new EqualSplitStrategy());
    }

    @Test
    void loadsOnlyThatGroupsExpensesInOrder() {
        final FakeStorage storage = new FakeStorage();
        storage.expenses.add(expense("e1", "g1", "Dinner", "60.00"));
        storage.expenses.add(expense("e2", "g2", "Other group", "5.00"));
        storage.expenses.add(expense("e3", "g1", "Taxi", "20.00"));
        final FakePresenter presenter = new FakePresenter();

        new LoadExpensesInteractor(storage, presenter).execute(new LoadExpensesInputData("g1"));

        final List<ExpenseSummary> loaded = presenter.outputData.getExpenses();
        assertEquals(2, loaded.size());
        assertEquals("e1", loaded.get(0).getExpenseId());
        assertEquals("Taxi", loaded.get(1).getDescription());
        assertEquals(new BigDecimal("10.00"), loaded.get(1).getShares().get("bob@mail.com"));
    }

    @Test
    void groupWithNoExpensesLoadsAnEmptyList() {
        final FakePresenter presenter = new FakePresenter();

        new LoadExpensesInteractor(new FakeStorage(), presenter)
                .execute(new LoadExpensesInputData("g1"));

        assertTrue(presenter.outputData.getExpenses().isEmpty());
    }
}
