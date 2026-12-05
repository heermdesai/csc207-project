package interface_adapter.view_dashboard;

import java.util.ArrayList;
import java.util.List;

/**
 * The state shown on the home dashboard: one row per group balance, one row per recent expense, and any error.
 */
public class ViewDashboardState {
    private List<BalanceRow> balances = new ArrayList<>();
    private List<ExpenseRow> recentExpenses = new ArrayList<>();
    private String errorMessage;

    /**
     * Returns the balances.
     * @return the balances
     */
    public List<BalanceRow> getBalances() {
        return new ArrayList<>(this.balances);
    }

    /**
     * Sets the balances.
     * @param balances the new balances
     */
    public void setBalances(List<BalanceRow> balances) {
        this.balances = new ArrayList<>(balances);
    }

    /**
     * Returns the recent expenses.
     * @return the recent expenses
     */
    public List<ExpenseRow> getRecentExpenses() {
        return new ArrayList<>(this.recentExpenses);
    }

    /**
     * Sets the recent expenses.
     * @param recentExpenses the new recent expenses
     */
    public void setRecentExpenses(List<ExpenseRow> recentExpenses) {
        this.recentExpenses = new ArrayList<>(recentExpenses);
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
     * One line in the dashboard's balances list: a group name and the user's balance as text.
     */
    public static class BalanceRow {
        private final String groupName;
        private final String text;
        private final int sign;

        /**
         * Creates a new balance row.
         * @param groupName the group name
         * @param text the text
         * @param sign the sign
         */
        public BalanceRow(String groupName, String text, int sign) {
            this.groupName = groupName;
            this.text = text;
            this.sign = sign;
        }

        /**
         * Returns the group name.
         * @return the group name
         */
        public String getGroupName() {
            return this.groupName;
        }

        /**
         * Returns the text.
         * @return the text
         */
        public String getText() {
            return this.text;
        }

        /**
         * Returns the sign.
         * @return the sign
         */
        public int getSign() {
            return this.sign;
        }
    }

    /**
     * One line in the dashboard's recent expenses list: a title and a details line.
     */
    public static class ExpenseRow {
        private final String title;
        private final String details;

        /**
         * Creates a new expense row.
         * @param title the title
         * @param details the details
         */
        public ExpenseRow(String title, String details) {
            this.title = title;
            this.details = details;
        }

        /**
         * Returns the title.
         * @return the title
         */
        public String getTitle() {
            return this.title;
        }

        /**
         * Returns the details.
         * @return the details
         */
        public String getDetails() {
            return this.details;
        }
    }
}
