package use_case.create_group;

/**
 * The input for the Create Group use case: the group's name, its base currency and who is creating it.
 */
public class CreateGroupInputData {
    private final String groupName;
    private final String creatorEmail;
    private final String baseCurrency;

    /**
     * Creates a new create group input data.
     * @param groupName the group name
     * @param creatorEmail the creator email
     * @param baseCurrency the base currency
     */
    public CreateGroupInputData(String groupName, String creatorEmail, String baseCurrency) {
        this.groupName = groupName;
        this.creatorEmail = creatorEmail;
        this.baseCurrency = baseCurrency;
    }
    /**
     * Returns the group name.
     * @return the group name
     */
    public String getGroupName() {
        return this.groupName;
    }
    /**
     * Returns the creator email.
     * @return the creator email
     */
    public String getCreatorEmail() {
        return this.creatorEmail;
    }
    /**
     * Returns the base currency.
     * @return the base currency
     */
    public String getBaseCurrency() {
        return this.baseCurrency;
    }
}

