package use_case.login;

/**
 * Output Data for the Login Use Case.
 */
public class LoginOutputData {

    private final String email;
    private final String name;
    private final boolean useCaseFailed;

    public LoginOutputData(String email, String name, boolean useCaseFailed) {
        this.email = email;
        this.name = name;
        this.useCaseFailed = useCaseFailed;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

}
