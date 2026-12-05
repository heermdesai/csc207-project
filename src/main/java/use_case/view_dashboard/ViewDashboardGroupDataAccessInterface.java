package use_case.view_dashboard;

import entity.Group;

import java.util.List;

public interface ViewDashboardGroupDataAccessInterface {
    /**
     * Returns the groups for member for the given email.
     * @param email the email
     * @return the groups for member
     */
    List<Group> getGroupsForMember(String email);
}
