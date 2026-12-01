package data_access;

import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import entity.SplitStrategy;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.add_expense.AddExpenseDataAccessInterface;
import use_case.view_balances.ViewBalancesDataAccessInterface;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Stores expenses and settlements in Supabase's "expenses" and "settlements" tables.
 * Groups come from the group storage it is given, so a group is only stored in one place.
 *
 * <p>getExpense, deleteExpense, replaceExpense and saveSettlement already match the
 * Delete Expense, Edit Expense and Settle Up storage interfaces from the open PRs;
 * once those are merged, add them to the implements list.</p>
 */
public class SupabaseExpenseDataAccessObject implements AddExpenseDataAccessInterface,
        ViewBalancesDataAccessInterface {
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

    /** Returns the expense with this id, or null if there isn't one. (Delete and Edit Expense) */
    public Expense getExpense(String expenseId) {
        JSONArray rows = supabase.select(EXPENSES, SupabaseClient.eq(ID, expenseId));
        return rows.isEmpty() ? null : expenseFromJson(rows.getJSONObject(0));
    }

    /** Removes the expense with this id. (Delete Expense) */
    public void deleteExpense(String expenseId) {
        supabase.delete(EXPENSES, SupabaseClient.eq(ID, expenseId));
    }

    /** Swaps the stored expense that has the same id for this one. (Edit Expense) */
    public void replaceExpense(Expense expense) {
        // Same id, so the upsert updates the existing row and keeps its place in the list
        supabase.upsert(EXPENSES, ID, toJson(expense));
    }

    /** Records a payment between two members. (Settle Up) */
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
            return new Expense(json.getString(ID), json.getString(GROUP_ID), json.getString(DESCRIPTION),
                    json.getString(PAYER), participants, money(json), json.getString(CURRENCY),
                    LocalDate.parse(json.getString(DATE)), splitStrategy(json.optString(SPLIT, EQUAL_SPLIT)));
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
