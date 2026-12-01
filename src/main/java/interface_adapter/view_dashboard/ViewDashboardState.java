package interface_adapter.view_dashboard;

import java.util.ArrayList;
import java.util.List;

public class ViewDashboardState {
    private List<BalanceRow> balances = new ArrayList<>();
    private List<ExpenseRow> recentExpenses = new ArrayList<>();
    private String errorMessage;

    public List<BalanceRow> getBalances() {
        return new ArrayList<>(balances);
    }

    public void setBalances(List<BalanceRow> balances) {
        this.balances = new ArrayList<>(balances);
    }

    public List<ExpenseRow> getRecentExpenses() {
        return new ArrayList<>(recentExpenses);
    }

    public void setRecentExpenses(List<ExpenseRow> recentExpenses) {
        this.recentExpenses = new ArrayList<>(recentExpenses);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public static class BalanceRow {
        private final String groupName;
        private final String text;
        private final int sign;

        public BalanceRow(String groupName, String text, int sign) {
            this.groupName = groupName;
            this.text = text;
            this.sign = sign;
        }

        public String getGroupName() {
            return groupName;
        }

        public String getText() {
            return text;
        }

        public int getSign() {
            return sign;
        }
    }

    public static class ExpenseRow {
        private final String title;
        private final String details;

        public ExpenseRow(String title, String details) {
            this.title = title;
            this.details = details;
        }

        public String getTitle() {
            return title;
        }

        public String getDetails() {
            return details;
        }
    }
}
