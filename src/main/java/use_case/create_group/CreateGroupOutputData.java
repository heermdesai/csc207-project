package use_case.create_group;

/**
 * The result of creating a group: its name and the join code to share.
 */
public class CreateGroupOutputData {
    private final String groupName;
    private final String joinCode;

    /**
     * Creates a new create group output data.
     * @param groupName the group name
     * @param joinCode the join code
     */
    public CreateGroupOutputData(String groupName, String joinCode) {
        this.groupName = groupName;
        this.joinCode = joinCode;
    }

    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }

    /**
     * Returns the join code.
     * @return the join code
     */
    public String getJoinCode() {
        return this.joinCode;
    }
}

