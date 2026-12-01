package data_access;

import entity.Expense;
import entity.Group;
import use_case.add_expense.AddExpenseDataAccessInterface;
import use_case.delete_expense.DeleteExpenseDataAccessInterface;
import use_case.edit_expense.EditExpenseDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps groups and expenses in memory (lost when the app closes).
 * Temporary until the team's file storage for groups exists.
 */
public class InMemoryExpenseDataAccessObject implements AddExpenseDataAccessInterface,
        DeleteExpenseDataAccessInterface, EditExpenseDataAccessInterface {
    private final Map<String, Group> groups = new HashMap<>();
    private final List<Expense> expenses = new ArrayList<>();

    /** Adds a group. Create Group will do this in the real app. */
    public void addGroup(Group group) {
        groups.put(group.getId(), group);
    }

    @Override
    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }

    @Override
    public void saveExpense(Expense expense) {
        expenses.add(expense);
    }

    /** Returns a copy, so code outside this class can't add or remove expenses directly. */
    public List<Expense> getExpenses() {
        return new ArrayList<>(expenses);
    }

    /** Returns the expense with this id, or null if there isn't one. */
    @Override
    public Expense getExpense(String expenseId) {
        for (Expense expense : expenses) {
            if (expense.getId().equals(expenseId)) {
                return expense;
            }
        }
        return null;
    }

    /** Removes the expense with this id. */
    @Override
    public void deleteExpense(String expenseId) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(expenseId)) {
                expenses.remove(i);
                return;
            }
        }
    }

    /** Swaps the old expense for the edited one (same id, same position in the list). */
    @Override
    public void replaceExpense(Expense newExpense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(newExpense.getId())) {
                expenses.set(i, newExpense);
                return;
            }
        }
    }
}
