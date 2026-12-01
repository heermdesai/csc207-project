package data_access;

import entity.Expense;
import entity.Group;
import entity.Settlement;
import use_case.add_expense.AddExpenseDataAccessInterface;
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
        implements AddExpenseDataAccessInterface, SettleUpDataAccessInterface,
        ViewBalancesDataAccessInterface {
    private final Map<String, Group> groups = new HashMap<>();
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Settlement> settlements = new ArrayList<>();
    private String currentEmail;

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

    public List<Expense> getExpenses() {
        return expenses;
    }

    @Override
    public List<Expense> getExpenses(String groupId) {
        List<Expense> groupExpenses = new ArrayList<>();
        for (Expense expense : expenses) {
            if (groupId.equals(expense.getGroupId())) {
                groupExpenses.add(expense);
            }
        }
        return groupExpenses;
    }

    @Override
    public List<Settlement> getSettlements(String groupId) {
        List<Settlement> groupSettlements = new ArrayList<>();
        for (Settlement settlement : settlements) {
            if (groupId.equals(settlement.getGroupId())) {
                groupSettlements.add(settlement);
            }
        }
        return groupSettlements;
    }

    @Override
    public String getCurrentEmail() {
        return currentEmail;
    }

    public void setCurrentEmail(String currentEmail) {
        this.currentEmail = currentEmail;
    }

    @Override
    public void saveSettlement(Settlement settlement) {
        settlements.add(settlement);
    }
}
