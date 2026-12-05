package interface_adapter.logout;

import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import use_case.logout.LogoutOutputBoundary;
import use_case.logout.LogoutOutputData;

/**
 * The Presenter for the Logout use case: clears the logged-in state and switches back to the login screen.
 */
public class LogoutPresenter implements LogoutOutputBoundary {

    private final ViewManagerModel viewManagerModel;
    private final LoggedInViewModel loggedInViewModel;
    private final LoginViewModel loginViewModel;

    /**
     * Creates a new logout presenter.
     * @param viewManagerModel the view manager model
     * @param loggedInViewModel the view model for logged in
     * @param loginViewModel the view model for login
     */
    public LogoutPresenter(ViewManagerModel viewManagerModel,
                           LoggedInViewModel loggedInViewModel,
                           LoginViewModel loginViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.loggedInViewModel = loggedInViewModel;
        this.loginViewModel = loginViewModel;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData outputData) {
        this.loggedInViewModel.setState(new LoggedInState());
        this.loggedInViewModel.firePropertyChanged();

        final LoginState loginState = this.loginViewModel.getState();
        loginState.setEmail(outputData.getEmail());
        loginState.setPassword("");
        loginState.setLoginError(null);
        this.loginViewModel.setState(loginState);
        this.loginViewModel.firePropertyChanged();

        this.viewManagerModel.setState(this.loginViewModel.getViewName());
        this.viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final LoginState loginState = this.loginViewModel.getState();
        loginState.setLoginError(errorMessage);
        this.loginViewModel.setState(loginState);
        this.loginViewModel.firePropertyChanged();

        this.viewManagerModel.setState(this.loginViewModel.getViewName());
        this.viewManagerModel.firePropertyChanged();
    }
}
