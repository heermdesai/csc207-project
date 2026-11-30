package use_case.join_group;

/**
 * What the user gives the Join Group use case: the code they typed and who they are.
 */
public class JoinGroupInputData {
    private final String joinCode;
    private final String email;

    public JoinGroupInputData(String joinCode, String email) {
        this.joinCode = joinCode;
        this.email = email;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public String getEmail() {
        return email;
    }
}