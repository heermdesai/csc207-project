package data_access;

import entity.Group;
import use_case.create_group.CreateGroupDataAccessInterface;
import use_case.delete_group.DeleteGroupDataAccessInterface;
import use_case.join_group.JoinGroupDataAccessInterface;
import use_case.view_dashboard.ViewDashboardGroupDataAccessInterface;
import use_case.view_members.ViewMembersDataAccessInterface;

/**
 * Everything the group use cases need from storage, in one type.
 * Both the file storage and the Supabase storage implement this, so AppBuilder can pick either one.
 */
public interface GroupDataAccess extends CreateGroupDataAccessInterface,
        JoinGroupDataAccessInterface, ViewMembersDataAccessInterface, ViewDashboardGroupDataAccessInterface,
        DeleteGroupDataAccessInterface {

    /** Returns the group with this id, or null if there isn't one. */
    @Override
    Group getGroup(String groupId);
}
