package use_case.login;

import entity.User;

import java.util.Locale;

/**
 * The Login Interactor.
 */
public class LoginInteractor implements LoginInputBoundary {

    static final String INCORRECT_CREDENTIALS = "Incorrect email or password.";

    private final LoginUserDataAccessInterface userDataAccessObject;
    private final LoginOutputBoundary loginPresenter;

    /**
     * Creates a new login interactor.
     * @param userDataAccessInterface the user data access interface
     * @param loginOutputBoundary the login output boundary
     */
    public LoginInteractor(LoginUserDataAccessInterface userDataAccessInterface,
                           LoginOutputBoundary loginOutputBoundary) {
        this.userDataAccessObject = userDataAccessInterface;
        this.loginPresenter = loginOutputBoundary;
    }

    @Override
    public void execute(LoginInputData loginInputData) {
        String email = "";
        if (loginInputData.getEmail() != null) {
            email = loginInputData.getEmail().trim().toLowerCase(Locale.ROOT);
        }
        final String password = loginInputData.getPassword();
        if (email.isEmpty() || password == null || password.isEmpty()) {
            this.loginPresenter.prepareFailView("Please enter your email and password.");
        }
        else if (!this.userDataAccessObject.existsByEmail(email)
                || !this.userDataAccessObject.get(email).checkPassword(password)) {
            this.loginPresenter.prepareFailView(INCORRECT_CREDENTIALS);
        }
        else {
            final User user = this.userDataAccessObject.get(email);
            this.userDataAccessObject.setCurrentEmail(user.getEmail());
            this.loginPresenter.prepareSuccessView(new LoginOutputData(user.getEmail(), user.getName(), false));
        }
    }

    @Override
    public void switchToSignupView() {
        this.loginPresenter.switchToSignupView();
    }
}
