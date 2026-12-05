package use_case.logout;

/**
 * What the Logout use case needs from storage: read and clear the logged-in user.
 */
public interface LogoutUserDataAccessInterface {

    /**
     * Returns the current email.
     * @return the current email
     */
    String getCurrentEmail();

    /**
     * Sets the current email.
     * @param email the new email
     */
    void setCurrentEmail(String email);
}
