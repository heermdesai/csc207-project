package use_case.view_dashboard;

import entity.Group;

import java.util.List;

/**
 * What the View Dashboard use case needs from group storage: the groups a user belongs to.
 */
public interface ViewDashboardGroupDataAccessInterface {
    /**
     * Returns the groups for member for the given email.
     * @param email the email
     * @return the groups for member
     */
    List<Group> getGroupsForMember(String email);
}
