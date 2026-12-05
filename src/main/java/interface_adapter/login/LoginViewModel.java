package interface_adapter.login;

import interface_adapter.ViewModel;

/**
 * The View Model for the Login View.
 */
public class LoginViewModel extends ViewModel<LoginState> {

    /**
     * Creates a new login view model.
     */
    public LoginViewModel() {
        super("log in");
        setState(new LoginState());
    }

}
