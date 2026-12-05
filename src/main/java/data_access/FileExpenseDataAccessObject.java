package data_access;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stores expenses and settlements in a local JSON file (expenses.json).
 */
public class FileExpenseDataAccessObject implements ExpenseDataAccess {
    private static final String EXPENSES = "expenses";
    private static final String SETTLEMENTS = "settlements";

    private final Path file;
    private final GroupDataAccess groups;
    private final Supplier<String> currentEmail;
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Settlement> settlements = new ArrayList<>();

    /**
     * Creates a new file expense data access object.
     * @param filePath the file path
     * @param groups the groups
     * @param currentEmail the current email
     */
    public FileExpenseDataAccessObject(String filePath, GroupDataAccess groups, Supplier<String> currentEmail) {
        this.file = Path.of(filePath);
        this.groups = groups;
        this.currentEmail = currentEmail;
        if (Files.exists(this.file)) {
            load();
        }
    }

    @Override
    public Group getGroup(String groupId) {
        return this.groups.getGroup(groupId);
    }

    @Override
    public void saveExpense(Expense expense) {
        this.expenses.add(expense);
        writeFile();
    }

    @Override
    public List<Expense> getExpenses(String groupId) {
        final List<Expense> result = new ArrayList<>();
        for (Expense expense : this.expenses) {
            if (expense.getGroupId().equals(groupId)) {
                result.add(expense);
            }
        }
        return result;
    }

    @Override
    public List<Settlement> getSettlements(String groupId) {
        final List<Settlement> result = new ArrayList<>();
        for (Settlement settlement : this.settlements) {
            if (settlement.getGroupId().equals(groupId)) {
                result.add(settlement);
            }
        }
        return result;
    }

    @Override
    public String getCurrentEmail() {
        return this.currentEmail.get();
    }

    /**
     * Saves the settlement.
     * @param settlement the settlement
     */
    public void saveSettlement(Settlement settlement) {
        this.settlements.add(settlement);
        writeFile();
    }

    private void load() {
        try {
            final JSONObject json = new JSONObject(Files.readString(this.file, StandardCharsets.UTF_8));
            final JSONArray expensesJson = json.optJSONArray(EXPENSES);
            for (int i = 0; expensesJson != null && i < expensesJson.length(); i++) {
                this.expenses.add(expenseFromJson(expensesJson.getJSONObject(i)));
            }
            final JSONArray settlementsJson = json.optJSONArray(SETTLEMENTS);
            for (int i = 0; settlementsJson != null && i < settlementsJson.length(); i++) {
                this.settlements.add(settlementFromJson(settlementsJson.getJSONObject(i)));
            }
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not read " + this.file, ex);
        }
    }

    @Override
    public Expense getExpense(String expenseId) {
        for (Expense expense : this.expenses) {
            if (expense.getId().equals(expenseId)) {
                return expense;
            }
        }
        return null;
    }

    @Override
    public void deleteExpense(String expenseId) {
        final int index = indexOfExpense(expenseId);
        if (index >= 0) {
            this.expenses.remove(index);
            writeFile();
        }
    }

    @Override
    public void replaceExpense(Expense newExpense) {
        final int index = indexOfExpense(newExpense.getId());
        if (index >= 0) {
            this.expenses.set(index, newExpense);
            writeFile();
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
    public void deleteAllForGroup(String groupId) {
        this.expenses.removeIf(expense -> expense.getGroupId().equals(groupId));
        this.settlements.removeIf(settlement -> settlement.getGroupId().equals(groupId));
        writeFile();
    }

    private void writeFile() {
        final JSONArray expensesJson = new JSONArray();
        for (Expense expense : this.expenses) {
            expensesJson.put(toJson(expense));
        }
        final JSONArray settlementsJson = new JSONArray();
        for (Settlement settlement : this.settlements) {
            settlementsJson.put(toJson(settlement));
        }
        final JSONObject json = new JSONObject();
        json.put(EXPENSES, expensesJson);
        json.put(SETTLEMENTS, settlementsJson);
        try {
            Files.writeString(this.file, json.toString(2), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not write " + this.file, ex);
        }
    }

    private static JSONObject toJson(Expense expense) {
        final JSONObject json = new JSONObject();
        json.put("id", expense.getId());
        json.put("groupId", expense.getGroupId());
        json.put("description", expense.getDescription());
        json.put("payer", expense.getPayerEmail());
        json.put("participants", new JSONArray(expense.getParticipantEmails()));
        json.put("amount", expense.getAmount().toPlainString());
        json.put("currency", expense.getCurrency());
        json.put("date", expense.getDate().toString());
        json.put("originalAmount", expense.getOriginalAmount().toPlainString());
        json.put("originalCurrency", expense.getOriginalCurrency());
        json.put("exchangeRate", expense.getExchangeRate().toPlainString());
        return json;
    }

    private static JSONObject toJson(Settlement settlement) {
        final JSONObject json = new JSONObject();
        json.put("id", settlement.getId());
        json.put("groupId", settlement.getGroupId());
        json.put("from", settlement.getFromEmail());
        json.put("to", settlement.getToEmail());
        json.put("amount", settlement.getAmount().toPlainString());
        json.put("date", settlement.getDate().toString());
        return json;
    }

    private static Expense expenseFromJson(JSONObject json) {
        final List<String> participants = new ArrayList<>();
        final JSONArray list = json.getJSONArray("participants");
        for (int i = 0; i < list.length(); i++) {
            participants.add(list.getString(i));
        }
        // Expenses saved before currencies were added have no original amount: use the normal amount, rate 1
        final String amount = json.getString("amount");
        final String currency = json.getString("currency");
        return new Expense(json.getString("id"), json.getString("groupId"), json.getString("description"),
                json.getString("payer"), participants, new BigDecimal(amount),
                currency, LocalDate.parse(json.getString("date")), new EqualSplitStrategy(),
                new BigDecimal(json.optString("originalAmount", amount)),
                json.optString("originalCurrency", currency),
                new BigDecimal(json.optString("exchangeRate", "1")));
    }

    private static Settlement settlementFromJson(JSONObject json) {
        return new Settlement(json.getString("id"), json.getString("groupId"), json.getString("from"),
                json.getString("to"), new BigDecimal(json.getString("amount")),
                LocalDate.parse(json.getString("date")));
    }
}
