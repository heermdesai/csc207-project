package data_access;

import entity.Expense;
import entity.Group;
import entity.Settlement;
import use_case.add_expense.AddExpenseDataAccessInterface;
import use_case.delete_expense.DeleteExpenseDataAccessInterface;
import use_case.edit_expense.EditExpenseDataAccessInterface;
import use_case.settle_up.SettleUpDataAccessInterface;
import use_case.view_balances.ViewBalancesDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps groups, expenses, and settlements in memory (lost when the app closes).
 * Temporary until the team's file storage for groups exists.
 */
public class InMemoryExpenseDataAccessObject
        implements AddExpenseDataAccessInterface,
        DeleteExpenseDataAccessInterface,
        EditExpenseDataAccessInterface,
        SettleUpDataAccessInterface,
        ViewBalancesDataAccessInterface {

    private final Map<String, Group> groups = new HashMap<>();
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Settlement> settlements = new ArrayList<>();
    private String currentEmail;

    /** Adds a group. Create Group will do this in the real app. */
    public void addGroup(Group group) {
        this.groups.put(group.getId(), group);
    }

    @Override
    public Group getGroup(String groupId) {
        return this.groups.get(groupId);
    }

    @Override
    public void saveExpense(Expense expense) {
        this.expenses.add(expense);
    }

    /**
     * Returns a copy, so code outside this class can't add or remove
     * expenses directly.
     */
    public List<Expense> getExpenses() {
        return new ArrayList<>(this.expenses);
    }

    /** Returns the expense with this id, or null if there isn't one. */
    @Override
    public Expense getExpense(String expenseId) {
        for (Expense expense : this.expenses) {
            if (expense.getId().equals(expenseId)) {
                return expense;
            }
        }
        return null;
    }

    /** Removes the expense with this id. */
    @Override
    public void deleteExpense(String expenseId) {
        final int index = indexOfExpense(expenseId);
        if (index >= 0) {
            this.expenses.remove(index);
        }
    }

    /** Swaps the old expense for the edited one (same id, same position). */
    @Override
    public void replaceExpense(Expense newExpense) {
        final int index = indexOfExpense(newExpense.getId());
        if (index >= 0) {
            this.expenses.set(index, newExpense);
        }
    }

    /**
     * Finds where an expense is in the list.
     * @param expenseId the expense's id
     * @return its position, or -1 if there is no expense with this id
     */
    private int indexOfExpense(String expenseId) {
        int index = -1;
        for (int i = 0; i < this.expenses.size() && index < 0; i++) {
            if (this.expenses.get(i).getId().equals(expenseId)) {
                index = i;
            }
        }
        return index;
    }

    @Override
    public List<Expense> getExpenses(String groupId) {
        final List<Expense> groupExpenses = new ArrayList<>();
        for (Expense expense : this.expenses) {
            if (groupId.equals(expense.getGroupId())) {
                groupExpenses.add(expense);
            }
        }
        return groupExpenses;
    }

    @Override
    public List<Settlement> getSettlements(String groupId) {
        final List<Settlement> groupSettlements = new ArrayList<>();
        for (Settlement settlement : this.settlements) {
            if (groupId.equals(settlement.getGroupId())) {
                groupSettlements.add(settlement);
            }
        }
        return groupSettlements;
    }

    @Override
    public String getCurrentEmail() {
        return this.currentEmail;
    }

    /**
     * Sets the current email.
     * @param currentEmail the new current email
     */
    public void setCurrentEmail(String currentEmail) {
        this.currentEmail = currentEmail;
    }

    @Override
    public void saveSettlement(Settlement settlement) {
        this.settlements.add(settlement);
    }
}