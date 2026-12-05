package use_case.view_members;

/**
 * Who is asking to see their groups.
 */
public class ViewMembersInputData {
    private final String email;

    /**
     * Creates a new view members input data.
     * @param email the email
     */
    public ViewMembersInputData(String email) {
        this.email = email;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }
}
