package app;

import javax.swing.*;

public class Main {
    /**
     * Starts the program.
     * @param args the command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.setProperty("apple.awt.application.name", "Splitter");
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addHomeView()
                .addCreateGroupView()
                .addJoinGroupView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addCreateGroupUseCase()
                .addJoinGroupUseCase()
                .addViewMembersUseCase()
                .addGroupView()
                .addAddExpenseUseCase()
                .addDeleteExpenseUseCase()
                .addEditExpenseUseCase()
                .addLoadExpensesUseCase()
                .addViewBalancesUseCase()
                .addSettleUpUseCase()
                .addDeleteGroupUseCase()
                .addViewDashboardUseCase()
                .build();

        application.setMinimumSize(new java.awt.Dimension(1100, 720));
        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
