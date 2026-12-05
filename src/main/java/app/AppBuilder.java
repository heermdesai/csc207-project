package app;

import data_access.ExpenseDataAccess;
import data_access.FileExpenseDataAccessObject;
import data_access.FrankfurterExchangeRateDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.FileGroupDataAccessObject;
import data_access.GroupDataAccess;
import data_access.SupabaseClient;
import data_access.SupabaseExpenseDataAccessObject;
import data_access.SupabaseGroupDataAccessObject;
import data_access.SupabaseUserDataAccessObject;
import data_access.UserDataAccess;
import entity.EqualSplitStrategy;
import entity.UserFactory;
import interface_adapter.add_expense.AddExpenseController;
import interface_adapter.add_expense.AddExpensePresenter;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.delete_expense.DeleteExpenseController;
import interface_adapter.delete_group.DeleteGroupController;
import interface_adapter.delete_group.DeleteGroupPresenter;
import interface_adapter.delete_group.DeleteGroupViewModel;
import interface_adapter.delete_expense.DeleteExpensePresenter;
import interface_adapter.edit_expense.EditExpenseController;
import interface_adapter.edit_expense.EditExpensePresenter;
import interface_adapter.load_expenses.LoadExpensesController;
import interface_adapter.load_expenses.LoadExpensesPresenter;

import interface_adapter.view_balances.ViewBalancesController;
import interface_adapter.view_balances.ViewBalancesPresenter;
import interface_adapter.view_balances.ViewBalancesViewModel;
import use_case.ExchangeRateDataAccessInterface;
import use_case.add_expense.AddExpenseInputBoundary;
import use_case.add_expense.AddExpenseInteractor;
import use_case.add_expense.AddExpenseOutputBoundary;
import use_case.delete_expense.DeleteExpenseInputBoundary;
import use_case.delete_group.DeleteGroupInputBoundary;
import use_case.delete_group.DeleteGroupInteractor;
import use_case.delete_group.DeleteGroupOutputBoundary;
import use_case.delete_expense.DeleteExpenseInteractor;
import use_case.delete_expense.DeleteExpenseOutputBoundary;
import use_case.edit_expense.EditExpenseInputBoundary;
import use_case.edit_expense.EditExpenseInteractor;
import use_case.edit_expense.EditExpenseOutputBoundary;
import use_case.load_expenses.LoadExpensesInputBoundary;
import use_case.load_expenses.LoadExpensesInteractor;
import use_case.load_expenses.LoadExpensesOutputBoundary;
import use_case.view_balances.ViewBalancesInputBoundary;
import use_case.view_balances.ViewBalancesInteractor;
import use_case.view_balances.ViewBalancesOutputBoundary;
import view.AddExpenseView;
import view.AppIcon;
import view.GroupView;
import interface_adapter.ViewManagerModel;
import interface_adapter.create_group.CreateGroupController;
import interface_adapter.create_group.CreateGroupPresenter;
import interface_adapter.create_group.CreateGroupViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.view_dashboard.ViewDashboardController;
import interface_adapter.view_dashboard.ViewDashboardPresenter;
import interface_adapter.view_dashboard.ViewDashboardViewModel;
import interface_adapter.view_members.ViewMembersController;
import interface_adapter.view_members.ViewMembersPresenter;
import interface_adapter.view_members.ViewMembersViewModel;
import use_case.create_group.CreateGroupInputBoundary;
import use_case.create_group.CreateGroupInteractor;
import use_case.create_group.CreateGroupOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.view_dashboard.ViewDashboardInputBoundary;
import use_case.view_dashboard.ViewDashboardInteractor;
import use_case.view_dashboard.ViewDashboardOutputBoundary;
import use_case.view_members.ViewMembersInputBoundary;
import use_case.view_members.ViewMembersInteractor;
import use_case.view_members.ViewMembersOutputBoundary;
import view.CreateGroupView;
import view.HomeView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;
import interface_adapter.join_group.JoinGroupController;
import interface_adapter.join_group.JoinGroupPresenter;
import interface_adapter.join_group.JoinGroupViewModel;
import use_case.join_group.JoinGroupInputBoundary;
import use_case.join_group.JoinGroupInteractor;
import use_case.join_group.JoinGroupOutputBoundary;
import view.JoinGroupView;

import use_case.settle_up.SuggestTransfersInputBoundary;
import use_case.settle_up.SuggestTransfersInteractor;
import use_case.settle_up.RecordSettlementInteractor;
import use_case.settle_up.SettleUpOutputBoundary;
import use_case.settle_up.RecordSettlementInputBoundary;
import interface_adapter.settle_up.SettleUpController;
import interface_adapter.settle_up.SettleUpPresenter;
import interface_adapter.settle_up.SettleUpViewModel;
import view.SettleUpView;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Builds the app: creates the storage (Supabase if supabase.properties exists, otherwise local files),
 * the views, and each use case's presenter, interactor and controller, and connects them together.
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(this.cardPanel, this.cardLayout, this.viewManagerModel);

    // If supabase.properties exists, accounts and groups are stored online in Supabase
    // (shared by every computer); otherwise they stay in local files (users.csv, groups.json)
    private final Optional<SupabaseClient> supabase = SupabaseClient.fromConfigFile(Path.of("supabase.properties"));

    final UserDataAccess userDataAccessObject = this.supabase
            .<UserDataAccess>map(client -> new SupabaseUserDataAccessObject(client, this.userFactory))
            .orElseGet(this::createFileDataAccessObject);

    private final GroupDataAccess groupDataAccessObject = this.supabase
            .<GroupDataAccess>map(SupabaseGroupDataAccessObject::new)
            .orElseGet(() -> new FileGroupDataAccessObject("groups.json"));

    private final ExpenseDataAccess expenseDataAccessObject = this.supabase
            .<ExpenseDataAccess>map(client -> new SupabaseExpenseDataAccessObject(client, this.groupDataAccessObject,
                    this.userDataAccessObject::getCurrentEmail))
            .orElseGet(() -> new FileExpenseDataAccessObject("expenses.json", this.groupDataAccessObject,
                    this.userDataAccessObject::getCurrentEmail));

    // Exchange rates come from the Frankfurter API (used when an expense is in another currency)
    private final ExchangeRateDataAccessInterface exchangeRateDataAccessObject =
            new FrankfurterExchangeRateDataAccessObject();

    private FileUserDataAccessObject createFileDataAccessObject() {
        try {
            return new FileUserDataAccessObject("users.csv", this.userFactory);
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private LoggedInViewModel loggedInViewModel;
    private HomeView homeView;
    private CreateGroupViewModel createGroupViewModel;
    private CreateGroupView createGroupView;
    private JoinGroupViewModel joinGroupViewModel;
    private JoinGroupView joinGroupView;
    private LoginView loginView;
    private GroupView groupView;
    private ViewBalancesViewModel viewBalancesViewModel;
    private AddExpenseViewModel addExpenseViewModel;
    private AddExpenseView addExpenseView;

    private SettleUpViewModel settleUpViewModel;
    private SettleUpView settleUpView;

    /**
     * Creates a new app builder.
     */
    public AppBuilder() {
        this.cardPanel.setLayout(this.cardLayout);
    }

    /**
     * Adds the signup view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addSignupView() {
        this.signupViewModel = new SignupViewModel();
        this.signupView = new SignupView(this.signupViewModel);
        this.cardPanel.add(this.signupView, this.signupView.getViewName());
        return this;
    }

    /**
     * Adds the login view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addLoginView() {
        this.loginViewModel = new LoginViewModel();
        this.loginView = new LoginView(this.loginViewModel);
        this.cardPanel.add(this.loginView, this.loginView.getViewName());
        return this;
    }

    /**
     * Adds the home view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addHomeView() {
        this.loggedInViewModel = new LoggedInViewModel();
        this.homeView = new HomeView(this.loggedInViewModel);
        this.cardPanel.add(this.homeView, this.homeView.getViewName());
        return this;
    }

    /**
     * Adds the signup use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(this.viewManagerModel,
                this.signupViewModel, this.loginViewModel);
        final SignupInputBoundary userSignupInteractor = new SignupInteractor(
                this.userDataAccessObject, signupOutputBoundary, this.userFactory);

        final SignupController controller = new SignupController(userSignupInteractor);
        this.signupView.setSignupController(controller);
        return this;
    }

    /**
     * Adds the login use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary = new LoginPresenter(this.viewManagerModel,
                this.loggedInViewModel, this.loginViewModel, this.signupViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                this.userDataAccessObject, loginOutputBoundary);

        final LoginController loginController = new LoginController(loginInteractor);
        this.loginView.setLoginController(loginController);
        return this;
    }


    /**
     * Adds the logout use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary = new LogoutPresenter(this.viewManagerModel,
                this.loggedInViewModel, this.loginViewModel);
        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(this.userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        this.homeView.setLogoutController(logoutController);
        return this;
    }

    /**
     * Adds the create group view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addCreateGroupView() {
        this.createGroupViewModel = new CreateGroupViewModel();
        this.createGroupView = new CreateGroupView(this.createGroupViewModel);
        this.homeView.setCreateGroupView(this.createGroupView);
        return this;
    }

    /**
     * Adds the create group use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addCreateGroupUseCase() {
        final CreateGroupOutputBoundary createGroupPresenter = new CreateGroupPresenter(this.createGroupViewModel);
        final CreateGroupInputBoundary createGroupInteractor =
                new CreateGroupInteractor(this.groupDataAccessObject, createGroupPresenter);
        this.createGroupView.setCreateGroupController(new CreateGroupController(createGroupInteractor));
        return this;
    }
    /**
     * Adds the join group view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addJoinGroupView() {
        this.joinGroupViewModel = new JoinGroupViewModel();
        this.joinGroupView = new JoinGroupView(this.joinGroupViewModel);
        this.homeView.setJoinGroupView(this.joinGroupView);
        return this;
    }

    /**
     * Adds the join group use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addJoinGroupUseCase() {
        final JoinGroupOutputBoundary joinGroupPresenter = new JoinGroupPresenter(this.joinGroupViewModel);
        final JoinGroupInputBoundary joinGroupInteractor =
                new JoinGroupInteractor(this.groupDataAccessObject, joinGroupPresenter);
        this.joinGroupView.setJoinGroupController(new JoinGroupController(joinGroupInteractor));
        return this;
    }

    /**
     * Adds the view dashboard use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addViewDashboardUseCase() {
        final ViewDashboardViewModel viewDashboardViewModel = new ViewDashboardViewModel();
        final ViewDashboardOutputBoundary viewDashboardPresenter = new ViewDashboardPresenter(viewDashboardViewModel);
        final ViewDashboardInputBoundary viewDashboardInteractor = new ViewDashboardInteractor(
                this.groupDataAccessObject, this.expenseDataAccessObject, this.userDataAccessObject,
                viewDashboardPresenter);
        this.homeView.setDashboard(new ViewDashboardController(viewDashboardInteractor), viewDashboardViewModel);
        return this;
    }

    /**
     * Adds the view members use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addViewMembersUseCase() {
        final ViewMembersViewModel viewMembersViewModel = new ViewMembersViewModel();
        final ViewMembersOutputBoundary viewMembersPresenter = new ViewMembersPresenter(viewMembersViewModel);
        final ViewMembersInputBoundary viewMembersInteractor =
                new ViewMembersInteractor(this.groupDataAccessObject, this.userDataAccessObject, viewMembersPresenter);
        this.homeView.setViewMembers(new ViewMembersController(viewMembersInteractor), viewMembersViewModel);
        return this;
    }
    /**
     * Adds the group view to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addGroupView() {
        this.viewBalancesViewModel = new ViewBalancesViewModel();
        this.groupView = new GroupView(this.viewBalancesViewModel);
        this.addExpenseViewModel = new AddExpenseViewModel();
        this.addExpenseView = new AddExpenseView(this.addExpenseViewModel);
        this.groupView.setAddExpenseView(this.addExpenseView, this.addExpenseViewModel);
        this.homeView.setGroupView(this.groupView);
        this.settleUpViewModel = new SettleUpViewModel();
        this.settleUpView = new SettleUpView(this.settleUpViewModel);
        return this;
    }

    /**
     * Adds the add expense use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addAddExpenseUseCase() {
        final AddExpenseOutputBoundary addExpensePresenter = new AddExpensePresenter(this.addExpenseViewModel);
        final AddExpenseInputBoundary addExpenseInteractor = new AddExpenseInteractor(
                this.expenseDataAccessObject, addExpensePresenter, new EqualSplitStrategy(),
                this.exchangeRateDataAccessObject);
        this.addExpenseView.setAddExpenseController(new AddExpenseController(addExpenseInteractor));
        return this;
    }

    /**
     * Adds the delete expense use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addDeleteExpenseUseCase() {
        final DeleteExpenseOutputBoundary deleteExpensePresenter = new DeleteExpensePresenter(this.addExpenseViewModel);
        final DeleteExpenseInputBoundary deleteExpenseInteractor =
                new DeleteExpenseInteractor(this.expenseDataAccessObject, deleteExpensePresenter);
        this.addExpenseView.setDeleteExpenseController(new DeleteExpenseController(deleteExpenseInteractor));
        return this;
    }

    /**
     * Adds the edit expense use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addEditExpenseUseCase() {
        final EditExpenseOutputBoundary editExpensePresenter = new EditExpensePresenter(this.addExpenseViewModel);
        final EditExpenseInputBoundary editExpenseInteractor = new EditExpenseInteractor(
                this.expenseDataAccessObject, editExpensePresenter, new EqualSplitStrategy(),
                this.exchangeRateDataAccessObject);
        this.addExpenseView.setEditExpenseController(new EditExpenseController(editExpenseInteractor));
        return this;
    }

    /**
     * Adds the load expenses use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addLoadExpensesUseCase() {
        final LoadExpensesOutputBoundary loadExpensesPresenter = new LoadExpensesPresenter(this.addExpenseViewModel);
        final LoadExpensesInputBoundary loadExpensesInteractor =
                new LoadExpensesInteractor(this.expenseDataAccessObject, loadExpensesPresenter);
        this.groupView.setLoadExpensesController(new LoadExpensesController(loadExpensesInteractor));
        return this;
    }

    /**
     * Adds the delete group use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addDeleteGroupUseCase() {
        final DeleteGroupViewModel deleteGroupViewModel = new DeleteGroupViewModel();
        final DeleteGroupOutputBoundary deleteGroupPresenter = new DeleteGroupPresenter(deleteGroupViewModel);
        final DeleteGroupInputBoundary deleteGroupInteractor = new DeleteGroupInteractor(
                this.groupDataAccessObject, this.expenseDataAccessObject, deleteGroupPresenter);
        this.groupView.setDeleteGroup(new DeleteGroupController(deleteGroupInteractor), deleteGroupViewModel);
        return this;
    }

    /**
     * Adds the view balances use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addViewBalancesUseCase() {
        final ViewBalancesOutputBoundary viewBalancesPresenter = new ViewBalancesPresenter(this.viewBalancesViewModel);
        final ViewBalancesInputBoundary viewBalancesInteractor =
                new ViewBalancesInteractor(this.expenseDataAccessObject, viewBalancesPresenter);
        this.groupView.setViewBalancesController(new ViewBalancesController(viewBalancesInteractor));
        return this;
    }

    /**
     * Adds the settle up use case to the app.
     * @return this builder, so calls can be chained
     */
    public AppBuilder addSettleUpUseCase() {
        final SettleUpOutputBoundary settleUpPresenter =
                new SettleUpPresenter(this.settleUpViewModel);

        final SuggestTransfersInputBoundary suggestTransfersInteractor =
                new SuggestTransfersInteractor(this.expenseDataAccessObject, settleUpPresenter);

        final RecordSettlementInputBoundary recordSettlementInteractor =
                new RecordSettlementInteractor(this.expenseDataAccessObject, settleUpPresenter);

        final SettleUpController settleUpController =
                new SettleUpController(suggestTransfersInteractor, recordSettlementInteractor);

        this.settleUpView.setSettleUpController(settleUpController);
        this.settleUpView.setSettleUpController(settleUpController);
        this.groupView.setSettleUpView(this.settleUpView, settleUpController);
        return this;
    }

    /**
     * Builds the app.
     * @return the j frame
     */
    public JFrame build() {
        final JFrame application = new JFrame("Splitter");
        AppIcon.apply(application);
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(this.cardPanel);

        this.viewManagerModel.setState(this.loginView.getViewName());
        this.viewManagerModel.firePropertyChanged();

        return application;
    }


}
