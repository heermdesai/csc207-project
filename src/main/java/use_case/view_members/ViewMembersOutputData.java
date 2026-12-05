package use_case.view_members;

import java.util.ArrayList;
import java.util.List;

/**
 * Every group the user belongs to, with its members.
 */
public class ViewMembersOutputData {
    private final List<GroupMembersData> groups;

    /**
     * Creates a new view members output data.
     * @param groups the groups
     */
    public ViewMembersOutputData(List<GroupMembersData> groups) {
        this.groups = new ArrayList<>(groups);
    }

    /**
     * Returns the groups.
     * @return the groups
     */
    public List<GroupMembersData> getGroups() {
        return new ArrayList<>(this.groups);
    }
}