package use_case.join_group;

import entity.Group;

/**
 * What Join Group needs from storage.
 */
public interface JoinGroupDataAccessInterface {
    /** Returns the group with this join code, or null if there isn't one. */
    Group getByJoinCode(String joinCode);

    /**
     * Saves.
     * @param group the group
     */
    void save(Group group);
}