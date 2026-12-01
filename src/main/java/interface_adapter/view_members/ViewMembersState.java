package interface_adapter.view_members;

import java.util.ArrayList;
import java.util.List;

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
        private final String details;
        private final String members;
        private final String inviteHint;
        private final List<String> memberEmails;

        public GroupRow(String groupId, String name, String details, List<String> memberEmails,
                        String inviteHint) {
            this.groupId = groupId;
            this.memberEmails = new ArrayList<>(memberEmails);
            this.name = name;
            this.details = details;
            this.members = String.join(", ", memberEmails);
            this.inviteHint = inviteHint;
        }

        public String getGroupId() {
            return groupId;
        }

        public List<String> getMemberEmails() {
            return new ArrayList<>(memberEmails);
        }

        public String getName() {
            return name;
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
