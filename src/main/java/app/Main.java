package app;

import javax.swing.JFrame;

/**
 * Starts the Splitter app: builds every view and use case with AppBuilder and shows the window.
 */
public class Main {
    private static final int MIN_WIDTH = 1100;
    private static final int MIN_HEIGHT = 720;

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

        application.setMinimumSize(new java.awt.Dimension(MIN_WIDTH, MIN_HEIGHT));
        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
