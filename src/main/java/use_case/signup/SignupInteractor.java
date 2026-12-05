package use_case.signup;

import entity.User;
import entity.UserFactory;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The Signup Interactor.
 */
public class SignupInteractor implements SignupInputBoundary {

    static final int MIN_PASSWORD_LENGTH = 8;
    static final int MAX_NAME_LENGTH = 40;
    private static final Pattern EMAIL_FORMAT = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final SignupUserDataAccessInterface userDataAccessObject;
    private final SignupOutputBoundary userPresenter;
    private final UserFactory userFactory;

    /**
     * Creates a new signup interactor.
     * @param signupDataAccessInterface the signup data access interface
     * @param signupOutputBoundary the signup output boundary
     * @param userFactory the user factory
     */
    public SignupInteractor(SignupUserDataAccessInterface signupDataAccessInterface,
                            SignupOutputBoundary signupOutputBoundary,
                            UserFactory userFactory) {
        this.userDataAccessObject = signupDataAccessInterface;
        this.userPresenter = signupOutputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(SignupInputData signupInputData) {
        String name = "";
        if (signupInputData.getName() != null) {
            name = signupInputData.getName().trim();
        }
        final String email = normalize(signupInputData.getEmail());
        final String password = signupInputData.getPassword();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            this.userPresenter.prepareFailView("Please fill in every field.");
        }
        else if (name.length() > MAX_NAME_LENGTH) {
            this.userPresenter.prepareFailView("Name must be " + MAX_NAME_LENGTH + " characters or less.");
        }
        else if (name.chars().anyMatch(Character::isISOControl)) {
            this.userPresenter.prepareFailView("Name contains invalid characters.");
        }
        else if (!EMAIL_FORMAT.matcher(email).matches()) {
            this.userPresenter.prepareFailView("Enter a valid email address.");
        }
        else if (password.length() < MIN_PASSWORD_LENGTH) {
            this.userPresenter.prepareFailView("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
        else if (!password.equals(signupInputData.getRepeatPassword())) {
            this.userPresenter.prepareFailView("Passwords don't match.");
        }
        else if (this.userDataAccessObject.existsByEmail(email)) {
            this.userPresenter.prepareFailView("An account with this email already exists.");
        }
        else {
            final User user = this.userFactory.create(name, email, password);
            this.userDataAccessObject.save(user);
            this.userPresenter.prepareSuccessView(new SignupOutputData(user.getEmail(), false));
        }
    }

    static String normalize(String email) {
        if (email == null) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public void switchToLoginView() {
        this.userPresenter.switchToLoginView();
    }
}
