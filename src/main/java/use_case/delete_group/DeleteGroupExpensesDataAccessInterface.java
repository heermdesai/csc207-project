package use_case.delete_group;

/**
 * What Delete Group needs from expense storage: removing everything that belonged to the group.
 */
public interface DeleteGroupExpensesDataAccessInterface {
    /** Removes every expense and settlement of this group. */
    void deleteAllForGroup(String groupId);
}
