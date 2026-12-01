package interface_adapter.logged_in;

/**
 * The State information representing the logged-in user.
 */
public class LoggedInState {

    private String email = "";
    private String name = "";

    public LoggedInState(LoggedInState copy) {
        email = copy.email;
        name = copy.name;
    }

    public LoggedInState() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
