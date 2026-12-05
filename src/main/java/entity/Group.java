package entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A group of members who share expenses. It has a join code for inviting people and a base currency
 * that all its balances are in.
 */
public class Group {

    private final String id;
    private final String name;
    private final String joinCode;
    private final String baseCurrency;
    private final String creatorEmail;
    private final List<String> memberEmails;

    /**
     * Creates a new group.
     * @param id the id
     * @param name the name
     * @param joinCode the join code
     * @param baseCurrency the base currency
     * @param creatorEmail the creator email
     */
    public Group(String id, String name, String joinCode,
                 String baseCurrency, String creatorEmail) {
        this.id = id;
        this.name = name;
        this.joinCode = joinCode;
        this.baseCurrency = baseCurrency;
        this.creatorEmail = normalize(creatorEmail);
        this.memberEmails = new ArrayList<>();
        this.memberEmails.add(this.creatorEmail);
    }


    /**
     * Returns the id.
     * @return the id
     */
    public String getId() {
        return this.id;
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
     * Returns the base currency.
     * @return the base currency
     */
    public String getBaseCurrency() {
        return this.baseCurrency;
    }

    /**
     * Returns the creator email.
     * @return the creator email
     */
    public String getCreatorEmail() {
        return this.creatorEmail;
    }

    /**
     * Returns the member emails.
     * @return the member emails
     */
    public List<String> getMemberEmails() {
        return new ArrayList<>(this.memberEmails);
    }

    /**
     * Returns whether the given email is a member.
     * @param email the email
     * @return true if member, false otherwise
     */
    public boolean isMember(String email) {
        return this.memberEmails.contains(normalize(email));
    }

    /**
     * Adds the member.
     * @param email the email
     */
    public void addMember(String email) {
        if (!isMember(email)) {
            this.memberEmails.add(normalize(email));
        }
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}