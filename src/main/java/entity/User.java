package entity;

import java.util.Objects;

/**
 * A user account, identified by its email address. Only a hash of the password is kept.
 */
public class User {

    private final String name;
    private final String email;
    private final String password;

    /**
     * Creates a new user.
     * @param name the name
     * @param email the email
     * @param password the password
     */
    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    /**
     * Returns the name.
     * @return the name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Returns the email.
     * @return the email
     */
    public String getEmail() {
        return this.email;
    }

    /** Returns the stored password hash (never the password itself). */
    public String getPassword() {
        return this.password;
    }

    /**
     * Checks whether a typed password is this user's password.
     * @param typedPassword the password as typed at login
     * @return true if it matches
     */
    public boolean checkPassword(String typedPassword) {
        return PasswordHasher.matches(typedPassword, this.password);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        return this.email.equals(((User) other).email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.email);
    }
}
