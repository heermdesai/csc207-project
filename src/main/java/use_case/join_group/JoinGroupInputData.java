package use_case.join_group;

/**
 * What the user gives the Join Group use case: the code they typed and who they are.
 */
public class JoinGroupInputData {
    private final String joinCode;
    private final String email;

    /**
     * Creates a new join group input data.
     * @param joinCode the join code
     * @param email the email
     */
    public JoinGroupInputData(String joinCode, String email) {
        this.joinCode = joinCode;
        this.email = email;
    }

    /**
     * Returns the join code.
     * @return the join code
     */
    public String getJoinCode() {
        return this.joinCode;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }
}