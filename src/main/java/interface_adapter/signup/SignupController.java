package interface_adapter.signup;

import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;

/**
 * Controller for the Signup Use Case.
 */
public class SignupController {

    private final SignupInputBoundary userSignupUseCaseInteractor;

    /**
     * Creates a new signup controller.
     * @param userSignupUseCaseInteractor the user signup use case interactor
     */
    public SignupController(SignupInputBoundary userSignupUseCaseInteractor) {
        this.userSignupUseCaseInteractor = userSignupUseCaseInteractor;
    }

    /**
     * Executes the Signup Use Case.
     * @param email the email to sign up
     * @param password1 the password
     * @param password2 the password repeated
     */
    public void execute(String name, String email, String password1, String password2) {
        final SignupInputData signupInputData = new SignupInputData(
                name, email, password1, password2);

        this.userSignupUseCaseInteractor.execute(signupInputData);
    }

    /**
     * Executes the "switch to LoginView" Use Case.
     */
    public void switchToLoginView() {
        this.userSignupUseCaseInteractor.switchToLoginView();
    }
}
