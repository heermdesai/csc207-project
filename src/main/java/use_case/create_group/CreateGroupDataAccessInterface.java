package use_case.create_group;

import entity.Group;

/**
 * What Create Group needs from storage.
 */
public interface CreateGroupDataAccessInterface {
    /**
     * Existses the by join code.
     * @param joinCode the join code
     * @return true if it succeeded, false otherwise
     */
    boolean existsByJoinCode(String joinCode);

    /**
     * Saves.
     * @param group the group
     */
    void save(Group group);
}