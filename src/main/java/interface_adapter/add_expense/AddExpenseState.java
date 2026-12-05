package interface_adapter.add_expense;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything the Add Expense screen needs to draw itself.
 * groupId and memberEmails are filled in when the user opens a group
 * (by the presenter that shows the group page).
 */
public class AddExpenseState {
    private String groupId = "";
    private String baseCurrency = "";
    private List<String> memberEmails = new ArrayList<>();
    private Map<String, String> memberNames = new LinkedHashMap<>();
    private List<String> expenseRows = new ArrayList<>();
    private List<String> expenseIds = new ArrayList<>();
    private List<ExpenseFormValues> expenseValues = new ArrayList<>();   // what each row was entered with
    private String errorMessage;
    private String successMessage;

    /**
     * Returns the group id.
     * @return the group id
     */
    public String getGroupId() {
        return this.groupId;
    }

    /**
     * Sets the group id.
     * @param groupId the new group id
     */
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    /**
     * Returns the base currency.
     * @return the base currency
     */
    public String getBaseCurrency() {
        return this.baseCurrency;
    }

    /**
     * Sets the base currency.
     * @param baseCurrency the new base currency
     */
    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    /**
     * Returns the member emails.
     * @return the member emails
     */
    public List<String> getMemberEmails() {
        return new ArrayList<>(this.memberEmails);
    }

    /**
     * Sets the member emails.
     * @param memberEmails the new member emails
     */
    public void setMemberEmails(List<String> memberEmails) {
        this.memberEmails = new ArrayList<>(memberEmails);
    }

    /**
     * Returns the member names.
     * @return the member names
     */
    public Map<String, String> getMemberNames() {
        return new LinkedHashMap<>(this.memberNames);
    }

    /**
     * Sets the member names.
     * @param memberNames the new member names
     */
    public void setMemberNames(Map<String, String> memberNames) {
        this.memberNames = new LinkedHashMap<>(memberNames);
    }

    /**
     * Returns the expense rows.
     * @return the expense rows
     */
    public List<String> getExpenseRows() {
        return new ArrayList<>(this.expenseRows);
    }

    /**
     * Sets the expense rows.
     * @param expenseRows the new expense rows
     */
    public void setExpenseRows(List<String> expenseRows) {
        this.expenseRows = new ArrayList<>(expenseRows);
    }

    /**
     * Adds the expense row.
     * @param row the row
     */
    public void addExpenseRow(String row) {
        this.expenseRows.add(row);
    }

    /**
     * Returns the expense ids.
     * @return the expense ids
     */
    public List<String> getExpenseIds() {
        return new ArrayList<>(this.expenseIds);
    }

    /**
     * Adds the expense id.
     * @param expenseId the expense id
     */
    public void addExpenseId(String expenseId) {
        this.expenseIds.add(expenseId);
    }

    /**
     * Returns the expense values.
     * @return the expense values
     */
    public List<ExpenseFormValues> getExpenseValues() {
        return new ArrayList<>(this.expenseValues);
    }

    /**
     * Adds the expense values.
     * @param values the values
     */
    public void addExpenseValues(ExpenseFormValues values) {
        this.expenseValues.add(values);
    }

    /** Empties the expense list: rows, ids and values together, so they stay lined up. */
    public void clearExpenses() {
        this.expenseRows.clear();
        this.expenseIds.clear();
        this.expenseValues.clear();
    }

    /**
     * Removes the expense at.
     * @param i the i
     */
    public void removeExpenseAt(int i) {
        this.expenseRows.remove(i);
        this.expenseIds.remove(i);
        this.expenseValues.remove(i);
    }

    /** Changes row i after an edit (its id stays the same). */
    public void replaceExpenseAt(int i, String row, ExpenseFormValues values) {
        this.expenseRows.set(i, row);
        this.expenseValues.set(i, values);
    }

    /**
     * Returns the error message.
     * @return the error message
     */
    public String getErrorMessage() {
        return this.errorMessage;
    }

    /**
     * Sets the error message.
     * @param errorMessage the new error message
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Returns the success message.
     * @return the success message
     */
    public String getSuccessMessage() {
        return this.successMessage;
    }

    /**
     * Sets the success message.
     * @param successMessage the new success message
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
