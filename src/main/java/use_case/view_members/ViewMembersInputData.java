package use_case.view_members;

/**
 * Who is asking to see their groups.
 */
public class ViewMembersInputData {
    private final String email;

    public ViewMembersInputData(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
