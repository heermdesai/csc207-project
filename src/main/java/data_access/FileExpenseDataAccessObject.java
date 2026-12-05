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

public class FileExpenseDataAccessObject implements ExpenseDataAccess {
    private static final String EXPENSES = "expenses";
    private static final String SETTLEMENTS = "settlements";

    private final Path file;
    private final GroupDataAccess groups;
    private final Supplier<String> currentEmail;
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Settlement> settlements = new ArrayList<>();

    public FileExpenseDataAccessObject(String filePath, GroupDataAccess groups, Supplier<String> currentEmail) {
        this.file = Path.of(filePath);
        this.groups = groups;
        this.currentEmail = currentEmail;
        if (Files.exists(file)) {
            load();
        }
    }

    @Override
    public Group getGroup(String groupId) {
        return groups.getGroup(groupId);
    }

    @Override
    public void saveExpense(Expense expense) {
        expenses.add(expense);
        writeFile();
    }

    @Override
    public List<Expense> getExpenses(String groupId) {
        List<Expense> result = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getGroupId().equals(groupId)) {
                result.add(expense);
            }
        }
        return result;
    }

    @Override
    public List<Settlement> getSettlements(String groupId) {
        List<Settlement> result = new ArrayList<>();
        for (Settlement settlement : settlements) {
            if (settlement.getGroupId().equals(groupId)) {
                result.add(settlement);
            }
        }
        return result;
    }

    @Override
    public String getCurrentEmail() {
        return currentEmail.get();
    }

    public void saveSettlement(Settlement settlement) {
        settlements.add(settlement);
        writeFile();
    }

    private void load() {
        try {
            JSONObject json = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
            JSONArray expensesJson = json.optJSONArray(EXPENSES);
            for (int i = 0; expensesJson != null && i < expensesJson.length(); i++) {
                expenses.add(expenseFromJson(expensesJson.getJSONObject(i)));
            }
            JSONArray settlementsJson = json.optJSONArray(SETTLEMENTS);
            for (int i = 0; settlementsJson != null && i < settlementsJson.length(); i++) {
                settlements.add(settlementFromJson(settlementsJson.getJSONObject(i)));
            }
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not read " + file, ex);
        }
    }

    @Override
    public Expense getExpense(String expenseId) {
        for (Expense expense : expenses) {
            if (expense.getId().equals(expenseId)) {
                return expense;
            }
        }
        return null;
    }

    @Override
    public void deleteExpense(String expenseId) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(expenseId)) {
                expenses.remove(i);
                writeFile();
                return;
            }
        }
    }

    @Override
    public void replaceExpense(Expense newExpense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId().equals(newExpense.getId())) {
                expenses.set(i, newExpense);
                writeFile();
                return;
            }
        }
    }

    @Override
    public void deleteAllForGroup(String groupId) {
        expenses.removeIf(expense -> expense.getGroupId().equals(groupId));
        settlements.removeIf(settlement -> settlement.getGroupId().equals(groupId));
        writeFile();
    }

    private void writeFile() {
        JSONArray expensesJson = new JSONArray();
        for (Expense expense : expenses) {
            expensesJson.put(toJson(expense));
        }
        JSONArray settlementsJson = new JSONArray();
        for (Settlement settlement : settlements) {
            settlementsJson.put(toJson(settlement));
        }
        JSONObject json = new JSONObject();
        json.put(EXPENSES, expensesJson);
        json.put(SETTLEMENTS, settlementsJson);
        try {
            Files.writeString(file, json.toString(2), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not write " + file, ex);
        }
    }

    private static JSONObject toJson(Expense expense) {
        JSONObject json = new JSONObject();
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
        JSONObject json = new JSONObject();
        json.put("id", settlement.getId());
        json.put("groupId", settlement.getGroupId());
        json.put("from", settlement.getFromEmail());
        json.put("to", settlement.getToEmail());
        json.put("amount", settlement.getAmount().toPlainString());
        json.put("date", settlement.getDate().toString());
        return json;
    }

    private static Expense expenseFromJson(JSONObject json) {
        List<String> participants = new ArrayList<>();
        JSONArray list = json.getJSONArray("participants");
        for (int i = 0; i < list.length(); i++) {
            participants.add(list.getString(i));
        }
        // Expenses saved before currencies were added have no original amount: use the normal amount, rate 1
        String amount = json.getString("amount");
        String currency = json.getString("currency");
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
