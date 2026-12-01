package use_case.view_members;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One group's name, join code, currency and members (with their names), ready to be shown.
 */
public class GroupMembersData {
    private final String groupId;
    private final String groupName;
    private final String joinCode;
    private final String baseCurrency;
    private final List<String> memberEmails;
    private final Map<String, String> memberNames;

    public GroupMembersData(String groupId, String groupName, String joinCode, String baseCurrency,
                            List<String> memberEmails, Map<String, String> memberNames) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.joinCode = joinCode;
        this.baseCurrency = baseCurrency;
        this.memberEmails = new ArrayList<>(memberEmails);
        this.memberNames = new LinkedHashMap<>(memberNames);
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

    public Map<String, String> getMemberNames() {
        return new LinkedHashMap<>(memberNames);
    }
}
