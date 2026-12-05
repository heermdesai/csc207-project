package interface_adapter.logged_in;

/**
 * The State information representing the logged-in user.
 */
public class LoggedInState {

    private String email = "";
    private String name = "";

    /**
     * Creates a new logged in state.
     * @param copy the copy
     */
    public LoggedInState(LoggedInState copy) {
        this.email = copy.email;
        this.name = copy.name;
    }

    /**
     * Creates a new logged in state.
     */
    public LoggedInState() {
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * Sets the email.
     * @param email the new email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the name.
     * @return the name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Sets the name.
     * @param name the new name
     */
    public void setName(String name) {
        this.name = name;
    }
}
