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

        /**
         * Creates a new group row.
         * @param groupId the group id
         * @param name the name
         * @param joinCode the join code
         * @param details the details
         * @param memberEmails the member emails
         * @param memberNames the member names
         * @param inviteHint the invite hint
         * @param baseCurrency the base currency
         */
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

        /**
         * Returns the base currency.
         * @return the base currency
         */
        public String getBaseCurrency() {
            return this.baseCurrency;
        }

        /**
         * Returns the group id.
         * @return the group id
         */
        public String getGroupId() {
            return this.groupId;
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

        /**
         * Returns the name for for the given email.
         * @param email the email
         * @return the name for
         */
        public String getNameFor(String email) {
            final String memberName = this.memberNames.get(email);
            String shown = memberName;
            if (shown == null || shown.isBlank()) {
                shown = email;
            }
            return shown;
        }

        /**
         * Returns the name.
         * @return the name
         */
        public String getName() {
            return this.name;
        }

        /**
         * Returns the join code.
         * @return the join code
         */
        public String getJoinCode() {
            return this.joinCode;
        }

        /**
         * Returns the details.
         * @return the details
         */
        public String getDetails() {
            return this.details;
        }

        /**
         * Returns the members.
         * @return the members
         */
        public String getMembers() {
            return this.members;
        }

        /** A reminder to share the code, or null if the group already has other members. */
        public String getInviteHint() {
            return this.inviteHint;
        }
    }

    /**
     * Returns the groups.
     * @return the groups
     */
    public List<GroupRow> getGroups() {
        return new ArrayList<>(this.groups);
    }

    /**
     * Sets the groups.
     * @param groups the new groups
     */
    public void setGroups(List<GroupRow> groups) {
        this.groups = new ArrayList<>(groups);
    }

    /**
     * Returns the error message.
     * @return the error message
     */
    public String getErrorMessage() {
        return this.errorMessage;
    }

    /**
     * Sets the error message.
     * @param errorMessage the new error message
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
