package use_case.view_members;

import entity.Group;

import java.util.List;

/**
 * What View Members needs from storage.
 */
public interface ViewMembersDataAccessInterface {
    /** Returns every group this email is a member of. */
    List<Group> getGroupsForMember(String email);
}
