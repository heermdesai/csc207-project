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

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // If supabase.properties exists, accounts and groups are stored online in Supabase
    // (shared by every computer); otherwise they stay in local files (users.csv, groups.json)
    private final Optional<SupabaseClient> supabase = SupabaseClient.fromConfigFile(Path.of("supabase.properties"));

    final UserDataAccess userDataAccessObject = supabase
            .<UserDataAccess>map(client -> new SupabaseUserDataAccessObject(client, userFactory))
            .orElseGet(this::createFileDataAccessObject);

    private final GroupDataAccess groupDataAccessObject = supabase
            .<GroupDataAccess>map(SupabaseGroupDataAccessObject::new)
            .orElseGet(() -> new FileGroupDataAccessObject("groups.json"));

    private final ExpenseDataAccess expenseDataAccessObject = supabase
            .<ExpenseDataAccess>map(client -> new SupabaseExpenseDataAccessObject(client, groupDataAccessObject,
                    userDataAccessObject::getCurrentEmail))
            .orElseGet(() -> new FileExpenseDataAccessObject("expenses.json", groupDataAccessObject,
                    userDataAccessObject::getCurrentEmail));

    // Exchange rates come from the Frankfurter API (used when an expense is in another currency)
    private final ExchangeRateDataAccessInterface exchangeRateDataAccessObject =
            new FrankfurterExchangeRateDataAccessObject();

    private FileUserDataAccessObject createFileDataAccessObject() {
        try {
            return new FileUserDataAccessObject("users.csv", userFactory);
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

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, signupView.getViewName());
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, loginView.getViewName());
        return this;
    }

    public AppBuilder addHomeView() {
        loggedInViewModel = new LoggedInViewModel();
        homeView = new HomeView(loggedInViewModel);
        cardPanel.add(homeView, homeView.getViewName());
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary = new SignupPresenter(viewManagerModel,
                signupViewModel, loginViewModel);
        final SignupInputBoundary userSignupInteractor = new SignupInteractor(
                userDataAccessObject, signupOutputBoundary, userFactory);

        SignupController controller = new SignupController(userSignupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary = new LoginPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel, signupViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(
                userDataAccessObject, loginOutputBoundary);

        LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }


    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary = new LogoutPresenter(viewManagerModel,
                loggedInViewModel, loginViewModel);
        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        homeView.setLogoutController(logoutController);
        return this;
    }

    public AppBuilder addCreateGroupView() {
        createGroupViewModel = new CreateGroupViewModel();
        createGroupView = new CreateGroupView(createGroupViewModel);
        homeView.setCreateGroupView(createGroupView);
        return this;
    }

    public AppBuilder addCreateGroupUseCase() {
        final CreateGroupOutputBoundary createGroupPresenter = new CreateGroupPresenter(createGroupViewModel);
        final CreateGroupInputBoundary createGroupInteractor =
                new CreateGroupInteractor(groupDataAccessObject, createGroupPresenter);
        createGroupView.setCreateGroupController(new CreateGroupController(createGroupInteractor));
        return this;
    }
    public AppBuilder addJoinGroupView() {
        joinGroupViewModel = new JoinGroupViewModel();
        joinGroupView = new JoinGroupView(joinGroupViewModel);
        homeView.setJoinGroupView(joinGroupView);
        return this;
    }

    public AppBuilder addJoinGroupUseCase() {
        final JoinGroupOutputBoundary joinGroupPresenter = new JoinGroupPresenter(joinGroupViewModel);
        final JoinGroupInputBoundary joinGroupInteractor =
                new JoinGroupInteractor(groupDataAccessObject, joinGroupPresenter);
        joinGroupView.setJoinGroupController(new JoinGroupController(joinGroupInteractor));
        return this;
    }

    public AppBuilder addViewDashboardUseCase() {
        final ViewDashboardViewModel viewDashboardViewModel = new ViewDashboardViewModel();
        final ViewDashboardOutputBoundary viewDashboardPresenter = new ViewDashboardPresenter(viewDashboardViewModel);
        final ViewDashboardInputBoundary viewDashboardInteractor = new ViewDashboardInteractor(
                groupDataAccessObject, expenseDataAccessObject, userDataAccessObject, viewDashboardPresenter);
        homeView.setDashboard(new ViewDashboardController(viewDashboardInteractor), viewDashboardViewModel);
        return this;
    }

    public AppBuilder addViewMembersUseCase() {
        final ViewMembersViewModel viewMembersViewModel = new ViewMembersViewModel();
        final ViewMembersOutputBoundary viewMembersPresenter = new ViewMembersPresenter(viewMembersViewModel);
        final ViewMembersInputBoundary viewMembersInteractor =
                new ViewMembersInteractor(groupDataAccessObject, userDataAccessObject, viewMembersPresenter);
        homeView.setViewMembers(new ViewMembersController(viewMembersInteractor), viewMembersViewModel);
        return this;
    }
    public AppBuilder addGroupView() {
        viewBalancesViewModel = new ViewBalancesViewModel();
        groupView = new GroupView(viewBalancesViewModel);
        addExpenseViewModel = new AddExpenseViewModel();
        addExpenseView = new AddExpenseView(addExpenseViewModel);
        groupView.setAddExpenseView(addExpenseView, addExpenseViewModel);
        homeView.setGroupView(groupView);
        settleUpViewModel = new SettleUpViewModel();
        settleUpView = new SettleUpView(settleUpViewModel);
        return this;
    }

    public AppBuilder addAddExpenseUseCase() {
        final AddExpenseOutputBoundary addExpensePresenter = new AddExpensePresenter(addExpenseViewModel);
        final AddExpenseInputBoundary addExpenseInteractor = new AddExpenseInteractor(
                expenseDataAccessObject, addExpensePresenter, new EqualSplitStrategy(), exchangeRateDataAccessObject);
        addExpenseView.setAddExpenseController(new AddExpenseController(addExpenseInteractor));
        return this;
    }

    public AppBuilder addDeleteExpenseUseCase() {
        final DeleteExpenseOutputBoundary deleteExpensePresenter = new DeleteExpensePresenter(addExpenseViewModel);
        final DeleteExpenseInputBoundary deleteExpenseInteractor =
                new DeleteExpenseInteractor(expenseDataAccessObject, deleteExpensePresenter);
        addExpenseView.setDeleteExpenseController(new DeleteExpenseController(deleteExpenseInteractor));
        return this;
    }

    public AppBuilder addEditExpenseUseCase() {
        final EditExpenseOutputBoundary editExpensePresenter = new EditExpensePresenter(addExpenseViewModel);
        final EditExpenseInputBoundary editExpenseInteractor = new EditExpenseInteractor(
                expenseDataAccessObject, editExpensePresenter, new EqualSplitStrategy(), exchangeRateDataAccessObject);
        addExpenseView.setEditExpenseController(new EditExpenseController(editExpenseInteractor));
        return this;
    }

    public AppBuilder addLoadExpensesUseCase() {
        final LoadExpensesOutputBoundary loadExpensesPresenter = new LoadExpensesPresenter(addExpenseViewModel);
        final LoadExpensesInputBoundary loadExpensesInteractor =
                new LoadExpensesInteractor(expenseDataAccessObject, loadExpensesPresenter);
        groupView.setLoadExpensesController(new LoadExpensesController(loadExpensesInteractor));
        return this;
    }

    public AppBuilder addDeleteGroupUseCase() {
        final DeleteGroupViewModel deleteGroupViewModel = new DeleteGroupViewModel();
        final DeleteGroupOutputBoundary deleteGroupPresenter = new DeleteGroupPresenter(deleteGroupViewModel);
        final DeleteGroupInputBoundary deleteGroupInteractor = new DeleteGroupInteractor(
                groupDataAccessObject, expenseDataAccessObject, deleteGroupPresenter);
        groupView.setDeleteGroup(new DeleteGroupController(deleteGroupInteractor), deleteGroupViewModel);
        return this;
    }

    public AppBuilder addViewBalancesUseCase() {
        final ViewBalancesOutputBoundary viewBalancesPresenter = new ViewBalancesPresenter(viewBalancesViewModel);
        final ViewBalancesInputBoundary viewBalancesInteractor =
                new ViewBalancesInteractor(expenseDataAccessObject, viewBalancesPresenter);
        groupView.setViewBalancesController(new ViewBalancesController(viewBalancesInteractor));
        return this;
    }

    public AppBuilder addSettleUpUseCase() {
        final SettleUpOutputBoundary settleUpPresenter =
                new SettleUpPresenter(settleUpViewModel);

        final SuggestTransfersInputBoundary suggestTransfersInteractor =
                new SuggestTransfersInteractor(expenseDataAccessObject, settleUpPresenter);

        final RecordSettlementInputBoundary recordSettlementInteractor =
                new RecordSettlementInteractor(expenseDataAccessObject, settleUpPresenter);

        final SettleUpController settleUpController =
                new SettleUpController(suggestTransfersInteractor, recordSettlementInteractor);

        settleUpView.setSettleUpController(settleUpController);
        settleUpView.setSettleUpController(settleUpController);
        groupView.setSettleUpView(settleUpView, settleUpController);
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Splitter");
        AppIcon.apply(application);
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(loginView.getViewName());
        viewManagerModel.firePropertyChanged();

        return application;
    }


}
