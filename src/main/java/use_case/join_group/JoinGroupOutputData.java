package use_case.join_group;

/**
 * What the Join Group use case sends back when it works.
 */
public class JoinGroupOutputData {
    private final String groupName;
    private final String joinCode;
    private final boolean alreadyMember;

    /**
     * Creates a new join group output data.
     * @param groupName the group name
     * @param joinCode the join code
     * @param alreadyMember the already member
     */
    public JoinGroupOutputData(String groupName, String joinCode, boolean alreadyMember) {
        this.groupName = groupName;
        this.joinCode = joinCode;
        this.alreadyMember = alreadyMember;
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

    /**
     * Returns whether this join group output data is already member.
     * @return true if already member, false otherwise
     */
    public boolean isAlreadyMember() {
        return this.alreadyMember;
    }
}
