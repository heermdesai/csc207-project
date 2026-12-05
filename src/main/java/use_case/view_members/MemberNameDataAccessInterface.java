package use_case.view_members;

public interface MemberNameDataAccessInterface {
    /**
     * Returns the name for the given email.
     * @param email the email
     * @return the name
     */
    String getName(String email);
}
