package use_case.logout;

/**
 * The Logout use case: forgets who is logged in and tells the presenter.
 */
public class LogoutInteractor implements LogoutInputBoundary {

    private final LogoutUserDataAccessInterface userDataAccessObject;
    private final LogoutOutputBoundary logoutPresenter;

    /**
     * Creates a new logout interactor.
     * @param userDataAccessObject the storage to use
     * @param logoutPresenter the presenter to send results to
     */
    public LogoutInteractor(LogoutUserDataAccessInterface userDataAccessObject,
                            LogoutOutputBoundary logoutPresenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.logoutPresenter = logoutPresenter;
    }

    @Override
    public void execute() {
        final String email = this.userDataAccessObject.getCurrentEmail();
        if (email == null) {
            this.logoutPresenter.prepareFailView("No user is currently logged in.");
        }
        else {
            this.userDataAccessObject.setCurrentEmail(null);
            this.logoutPresenter.prepareSuccessView(new LogoutOutputData(email));
        }
    }
}
