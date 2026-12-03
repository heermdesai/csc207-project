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

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }

    public List<String> getMemberEmails() {
        return new ArrayList<>(memberEmails);
    }

    public void setMemberEmails(List<String> memberEmails) {
        this.memberEmails = new ArrayList<>(memberEmails);
    }

    public Map<String, String> getMemberNames() {
        return new LinkedHashMap<>(memberNames);
    }

    public void setMemberNames(Map<String, String> memberNames) {
        this.memberNames = new LinkedHashMap<>(memberNames);
    }

    public List<String> getExpenseRows() {
        return new ArrayList<>(expenseRows);
    }

    public void setExpenseRows(List<String> expenseRows) {
        this.expenseRows = new ArrayList<>(expenseRows);
    }

    public void addExpenseRow(String row) {
        this.expenseRows.add(row);
    }

    public List<String> getExpenseIds() {
        return new ArrayList<>(expenseIds);
    }

    public void addExpenseId(String expenseId) {
        this.expenseIds.add(expenseId);
    }

    public List<ExpenseFormValues> getExpenseValues() {
        return new ArrayList<>(expenseValues);
    }

    public void addExpenseValues(ExpenseFormValues values) {
        this.expenseValues.add(values);
    }

    /** Empties the expense list: rows, ids and values together, so they stay lined up. */
    public void clearExpenses() {
        this.expenseRows.clear();
        this.expenseIds.clear();
        this.expenseValues.clear();
    }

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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
