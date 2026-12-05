package use_case.logout;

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
