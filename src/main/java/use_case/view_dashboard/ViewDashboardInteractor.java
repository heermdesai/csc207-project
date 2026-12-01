package use_case.view_dashboard;

import entity.BalanceCalculator;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import use_case.view_members.MemberNameDataAccessInterface;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class ViewDashboardInteractor implements ViewDashboardInputBoundary {
    static final int RECENT_LIMIT = 5;

    private final ViewDashboardGroupDataAccessInterface groupDataAccess;
    private final ViewDashboardExpenseDataAccessInterface expenseDataAccess;
    private final MemberNameDataAccessInterface nameDataAccess;
    private final ViewDashboardOutputBoundary presenter;
    private final BalanceCalculator balanceCalculator = new BalanceCalculator();

    public ViewDashboardInteractor(ViewDashboardGroupDataAccessInterface groupDataAccess,
                                   ViewDashboardExpenseDataAccessInterface expenseDataAccess,
                                   MemberNameDataAccessInterface nameDataAccess,
                                   ViewDashboardOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.expenseDataAccess = expenseDataAccess;
        this.nameDataAccess = nameDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewDashboardInputData inputData) {
        final String email = inputData.getEmail();
        if (email == null || email.isBlank()) {
            presenter.prepareFailView("You need to be logged in to see your dashboard.");
            return;
        }

        final List<GroupBalanceData> balances = new ArrayList<>();
        final List<RecentExpenseData> recent = new ArrayList<>();
        for (Group group : groupDataAccess.getGroupsForMember(email)) {
            final List<Expense> expenses = expenseDataAccess.getExpenses(group.getId());
            final List<Settlement> settlements = expenseDataAccess.getSettlements(group.getId());
            final Map<String, BigDecimal> groupBalances =
                    balanceCalculator.calculate(group.getMemberEmails(), expenses, settlements);
            balances.add(new GroupBalanceData(group.getName(), group.getBaseCurrency(),
                    groupBalances.getOrDefault(email, BigDecimal.ZERO)));

            for (Expense expense : expenses) {
                recent.add(new RecentExpenseData(expense.getDescription(), group.getName(),
                        nameDataAccess.getName(expense.getPayerEmail()), email.equals(expense.getPayerEmail()),
                        expense.getAmount(), expense.getCurrency(), expense.getDate()));
            }
        }

        final List<RecentExpenseData> newestFirst = new ArrayList<>();
        for (int i = recent.size() - 1; i >= 0; i--) {
            newestFirst.add(recent.get(i));
        }
        newestFirst.sort(Comparator.comparing(RecentExpenseData::getDate).reversed());
        presenter.prepareSuccessView(new ViewDashboardOutputData(balances,
                newestFirst.subList(0, Math.min(RECENT_LIMIT, newestFirst.size()))));
    }
}
