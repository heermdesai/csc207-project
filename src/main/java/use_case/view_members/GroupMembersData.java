package use_case.view_members;

import java.util.ArrayList;
import java.util.List;

/**
 * One group's name, join code, currency and members, ready to be shown.
 */
public class GroupMembersData {
    private final String groupId;
    private final String groupName;
    private final String joinCode;
    private final String baseCurrency;
    private final List<String> memberEmails;

    public GroupMembersData(String groupId, String groupName, String joinCode, String baseCurrency,
                            List<String> memberEmails) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.joinCode = joinCode;
        this.baseCurrency = baseCurrency;
        this.memberEmails = new ArrayList<>(memberEmails);
    }

    public String getGroupId() {
        return groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getJoinCode() {
        return joinCode;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public List<String> getMemberEmails() {
        return new ArrayList<>(memberEmails);
    }
}
