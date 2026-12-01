package use_case.view_dashboard;

import entity.Group;

import java.util.List;

public interface ViewDashboardGroupDataAccessInterface {
    List<Group> getGroupsForMember(String email);
}
