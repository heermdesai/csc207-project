package interface_adapter.login;

import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/**
 * The controller for the Login Use Case.
 */
public class LoginController {

    private final LoginInputBoundary loginUseCaseInteractor;

    /**
     * Creates a new login controller.
     * @param loginUseCaseInteractor the login use case interactor
     */
    public LoginController(LoginInputBoundary loginUseCaseInteractor) {
        this.loginUseCaseInteractor = loginUseCaseInteractor;
    }

    /**
     * Executes the Login Use Case.
     * @param email the email of the user logging in
     * @param password the password of the user logging in
     */
    public void execute(String email, String password) {
        final LoginInputData loginInputData = new LoginInputData(
                email, password);

        this.loginUseCaseInteractor.execute(loginInputData);
    }

    /**
     * Switches to the Sign Up view.
     */
    public void switchToSignupView() {
        this.loginUseCaseInteractor.switchToSignupView();
    }
}
