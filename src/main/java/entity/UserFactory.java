package entity;

import java.util.Locale;

/**
 * Factory for creating User objects.
 */
public class UserFactory {

    /**
     * Creates a new account. The password is hashed here, so it is never stored as typed.
     * @param name the name other members see
     * @param email the account's email
     * @param password the password as typed
     * @return the new user
     */
    public User create(String name, String email, String password) {
        return new User(name.trim(), email, PasswordHasher.hash(password));
    }

    /**
     * Rebuilds a saved account from storage.
     * Accounts saved before names existed get a name made from their email.
     * @param name the saved name, or blank if there is none
     * @param email the account's email
     * @param passwordHash the hash that was stored (already hashed, so it isn't hashed again)
     * @return the user
     */
    public User restore(String name, String email, String passwordHash) {
        if (name == null || name.isBlank()) {
            return new User(nameFromEmail(email), email, passwordHash);
        }
        return new User(name, email, passwordHash);
    }

    /**
     * Makes a readable name from an email, like "Heer" from "heer.desai@mail.com".
     * @param email the email
     * @return the name
     */
    public static String nameFromEmail(String email) {
        if (email == null || email.isBlank()) {
            return "";
        }
        final String first = email.split("@")[0].split("[._\\-+]")[0];
        if (first.isEmpty()) {
            return email;
        }
        return first.substring(0, 1).toUpperCase(Locale.ROOT) + first.substring(1);
    }
}
