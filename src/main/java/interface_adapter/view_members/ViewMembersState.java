package interface_adapter.view_members;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The list of groups the screen should show, already turned into display text.
 */
public class ViewMembersState {
    private List<GroupRow> groups = new ArrayList<>();
    private String errorMessage;

    /**
     * One group as the screen shows it.
     */
    public static class GroupRow {
        private final String groupId;
        private final String name;
        private final String joinCode;
        private final String details;
        private final String members;
        private final String inviteHint;
        private final String baseCurrency;
        private final List<String> memberEmails;
        private final Map<String, String> memberNames;

        public GroupRow(String groupId, String name, String joinCode, String details, List<String> memberEmails,
                        Map<String, String> memberNames, String inviteHint, String baseCurrency) {
            this.groupId = groupId;
            this.joinCode = joinCode;
            this.memberEmails = new ArrayList<>(memberEmails);
            this.memberNames = new LinkedHashMap<>(memberNames);
            this.name = name;
            this.details = details;
            final List<String> names = new ArrayList<>();
            for (String email : memberEmails) {
                names.add(getNameFor(email));
            }
            this.members = String.join(", ", names);
            this.inviteHint = inviteHint;
            this.baseCurrency = baseCurrency;
        }

        public String getBaseCurrency() {
            return baseCurrency;
        }

        public String getGroupId() {
            return groupId;
        }

        public List<String> getMemberEmails() {
            return new ArrayList<>(memberEmails);
        }

        public Map<String, String> getMemberNames() {
            return new LinkedHashMap<>(memberNames);
        }

        public String getNameFor(String email) {
            final String memberName = memberNames.get(email);
            return memberName == null || memberName.isBlank() ? email : memberName;
        }

        public String getName() {
            return name;
        }

        public String getJoinCode() {
            return joinCode;
        }

        public String getDetails() {
            return details;
        }

        public String getMembers() {
            return members;
        }

        /** A reminder to share the code, or null if the group already has other members. */
        public String getInviteHint() {
            return inviteHint;
        }
    }

    public List<GroupRow> getGroups() {
        return new ArrayList<>(groups);
    }

    public void setGroups(List<GroupRow> groups) {
        this.groups = new ArrayList<>(groups);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
