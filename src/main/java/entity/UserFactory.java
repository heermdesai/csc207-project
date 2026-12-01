package entity;

/**
 * Factory for creating User objects.
 */
public class UserFactory {

    /**
     * Creates a new account. The password is hashed here, so it is never stored as typed.
     * @param email the account's email
     * @param password the password as typed
     * @return the new user
     */
    public User create(String email, String password) {
        return new User(email, PasswordHasher.hash(password));
    }

    /**
     * Rebuilds a saved account from storage.
     * @param email the account's email
     * @param passwordHash the hash that was stored (already hashed, so it isn't hashed again)
     * @return the user
     */
    public User restore(String email, String passwordHash) {
        return new User(email, passwordHash);
    }
}
