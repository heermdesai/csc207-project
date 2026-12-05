package data_access;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import entity.SplitStrategy;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stores expenses and settlements in Supabase's "expenses" and "settlements" tables.
 * Groups come from the group storage it is given, so a group is only stored in one place.
 */
public class SupabaseExpenseDataAccessObject implements ExpenseDataAccess {
    private static final String EXPENSES = "expenses";
    private static final String SETTLEMENTS = "settlements";
    private static final String ID = "id";
    private static final String GROUP_ID = "group_id";
    private static final String DESCRIPTION = "description";
    private static final String PAYER = "payer_email";
    private static final String PARTICIPANTS = "participants";
    private static final String AMOUNT = "amount";
    private static final String CURRENCY = "currency";
    private static final String DATE = "date";
    private static final String ORIGINAL_AMOUNT = "original_amount";
    private static final String ORIGINAL_CURRENCY = "original_currency";
    private static final String EXCHANGE_RATE = "exchange_rate";
    private static final String SPLIT = "split";
    private static final String EQUAL_SPLIT = "equal";
    private static final String FROM = "from_email";
    private static final String TO = "to_email";

    private final SupabaseClient supabase;
    private final GroupDataAccess groups;
    private final Supplier<String> currentEmail;

    /**
     * Creates the expense storage.
     * @param supabase the Supabase project to use
     * @param groups where groups are stored
     * @param currentEmail gives the email of whoever is logged in (from the user storage)
     */
    public SupabaseExpenseDataAccessObject(SupabaseClient supabase, GroupDataAccess groups,
                                           Supplier<String> currentEmail) {
        this.supabase = supabase;
        this.groups = groups;
        this.currentEmail = currentEmail;
    }

    @Override
    public Group getGroup(String groupId) {
        return groups.getGroup(groupId);
    }

    @Override
    public void saveExpense(Expense expense) {
        supabase.upsert(EXPENSES, ID, toJson(expense));
    }

    @Override
    public List<Expense> getExpenses(String groupId) {
        JSONArray rows = supabase.select(EXPENSES, SupabaseClient.eq(GROUP_ID, groupId));
        List<Expense> expenses = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            expenses.add(expenseFromJson(rows.getJSONObject(i)));
        }
        return expenses;
    }

    @Override
    public List<Settlement> getSettlements(String groupId) {
        JSONArray rows = supabase.select(SETTLEMENTS, SupabaseClient.eq(GROUP_ID, groupId));
        List<Settlement> settlements = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            settlements.add(settlementFromJson(rows.getJSONObject(i)));
        }
        return settlements;
    }

    @Override
    public String getCurrentEmail() {
        return currentEmail.get();
    }

    /** Returns the expense with this id, or null if there isn't one. */
    public Expense getExpense(String expenseId) {
        JSONArray rows = supabase.select(EXPENSES, SupabaseClient.eq(ID, expenseId));
        return rows.isEmpty() ? null : expenseFromJson(rows.getJSONObject(0));
    }

    /** Removes the expense with this id. */
    public void deleteExpense(String expenseId) {
        supabase.delete(EXPENSES, SupabaseClient.eq(ID, expenseId));
    }

    /** Swaps the stored expense that has the same id for this one. */
    public void replaceExpense(Expense expense) {
        // Same id, so the upsert updates the existing row and keeps its place in the list
        supabase.upsert(EXPENSES, ID, toJson(expense));
    }

    /** Removes every expense and settlement of this group. */
    @Override
    public void deleteAllForGroup(String groupId) {
        supabase.delete(EXPENSES, SupabaseClient.eq(GROUP_ID, groupId));
        supabase.delete(SETTLEMENTS, SupabaseClient.eq(GROUP_ID, groupId));
    }

    /** Records a payment between two members. */
    public void saveSettlement(Settlement settlement) {
        JSONObject json = new JSONObject();
        json.put(ID, settlement.getId());
        json.put(GROUP_ID, settlement.getGroupId());
        json.put(FROM, settlement.getFromEmail());
        json.put(TO, settlement.getToEmail());
        json.put(AMOUNT, settlement.getAmount().toPlainString());
        json.put(DATE, settlement.getDate().toString());
        supabase.upsert(SETTLEMENTS, ID, json);
    }

    private static JSONObject toJson(Expense expense) {
        JSONObject json = new JSONObject();
        json.put(ID, expense.getId());
        json.put(GROUP_ID, expense.getGroupId());
        json.put(DESCRIPTION, expense.getDescription());
        json.put(PAYER, expense.getPayerEmail());
        json.put(PARTICIPANTS, new JSONArray(expense.getParticipantEmails()));
        // Sent as text so no cents are lost to rounding on the way
        json.put(AMOUNT, expense.getAmount().toPlainString());
        json.put(CURRENCY, expense.getCurrency());
        json.put(DATE, expense.getDate().toString());
        json.put(ORIGINAL_AMOUNT, expense.getOriginalAmount().toPlainString());
        json.put(ORIGINAL_CURRENCY, expense.getOriginalCurrency());
        json.put(EXCHANGE_RATE, expense.getExchangeRate().toPlainString());
        // Equal split is the only strategy so far
        json.put(SPLIT, EQUAL_SPLIT);
        return json;
    }

    private static Expense expenseFromJson(JSONObject json) {
        try {
            List<String> participants = new ArrayList<>();
            JSONArray list = json.getJSONArray(PARTICIPANTS);
            for (int i = 0; i < list.length(); i++) {
                participants.add(list.getString(i));
            }
            // Rows saved before currencies were added have no original amount: use the normal amount, rate 1
            BigDecimal amount = money(json);
            String currency = json.getString(CURRENCY);
            BigDecimal originalAmount = json.isNull(ORIGINAL_AMOUNT) ? amount
                    : new BigDecimal(json.get(ORIGINAL_AMOUNT).toString()).setScale(2, RoundingMode.HALF_UP);
            String originalCurrency = json.isNull(ORIGINAL_CURRENCY) ? currency : json.getString(ORIGINAL_CURRENCY);
            BigDecimal rate = json.isNull(EXCHANGE_RATE) ? BigDecimal.ONE
                    : new BigDecimal(json.get(EXCHANGE_RATE).toString());
            return new Expense(json.getString(ID), json.getString(GROUP_ID), json.getString(DESCRIPTION),
                    json.getString(PAYER), participants, amount, currency,
                    LocalDate.parse(json.getString(DATE)), splitStrategy(json.optString(SPLIT, EQUAL_SPLIT)),
                    originalAmount, originalCurrency, rate);
        }
        catch (JSONException ex) {
            throw new RuntimeException("An expense row in Supabase is missing data: " + json, ex);
        }
    }

    private static Settlement settlementFromJson(JSONObject json) {
        try {
            return new Settlement(json.getString(ID), json.getString(GROUP_ID), json.getString(FROM),
                    json.getString(TO), money(json), LocalDate.parse(json.getString(DATE)));
        }
        catch (JSONException ex) {
            throw new RuntimeException("A settlement row in Supabase is missing data: " + json, ex);
        }
    }

    /** Supabase sends amounts back as numbers; turn them into exact dollars and cents. */
    private static BigDecimal money(JSONObject json) {
        return new BigDecimal(json.get(AMOUNT).toString()).setScale(2, RoundingMode.HALF_UP);
    }

    private static SplitStrategy splitStrategy(String name) {
        if (EQUAL_SPLIT.equals(name)) {
            return new EqualSplitStrategy();
        }
        throw new IllegalStateException("Unknown split type in Supabase: " + name);
    }
}
