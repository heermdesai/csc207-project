package use_case.delete_group;

import entity.Group;

/**
 * What Delete Group needs from group storage.
 */
public interface DeleteGroupDataAccessInterface {
    /** Returns the group with this id, or null if there isn't one. */
    Group getGroup(String groupId);

    /** Removes the group with this id. */
    void deleteGroup(String groupId);
}
