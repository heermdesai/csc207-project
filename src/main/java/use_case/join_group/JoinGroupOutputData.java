package use_case.join_group;

/**
 * What the Join Group use case sends back when it works.
 */
public class JoinGroupOutputData {
    private final String groupName;
    private final String joinCode;
    private final boolean alreadyMember;

    public JoinGroupOutputData(String groupName, String joinCode, boolean alreadyMember) {
        this.groupName = groupName;
        this.joinCode = joinCode;
        this.alreadyMember = alreadyMember;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public boolean isAlreadyMember() {
        return alreadyMember;
    }
}
