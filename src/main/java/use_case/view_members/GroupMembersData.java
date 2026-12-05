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

    /**
     * Creates a new group members data.
     * @param groupId the group id
     * @param groupName the group name
     * @param joinCode the join code
     * @param baseCurrency the base currency
     * @param memberEmails the member emails
     * @param memberNames the member names
     */
    public GroupMembersData(String groupId, String groupName, String joinCode, String baseCurrency,
                            List<String> memberEmails, Map<String, String> memberNames) {
        this.groupId = groupId;
        this.groupName = groupName;
        this.joinCode = joinCode;
        this.baseCurrency = baseCurrency;
        this.memberEmails = new ArrayList<>(memberEmails);
        this.memberNames = new LinkedHashMap<>(memberNames);
    }

    /**
     * Returns the group id.
     * @return the group id
     */
    public String getGroupId() {
        return this.groupId;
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
     * Returns the base currency.
     * @return the base currency
     */
    public String getBaseCurrency() {
        return this.baseCurrency;
    }

    /**
     * Returns the member emails.
     * @return the member emails
     */
    public List<String> getMemberEmails() {
        return new ArrayList<>(this.memberEmails);
    }

    /**
     * Returns the member names.
     * @return the member names
     */
    public Map<String, String> getMemberNames() {
        return new LinkedHashMap<>(this.memberNames);
    }
}
