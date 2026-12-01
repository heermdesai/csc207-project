package entity;

import java.util.Objects;

/**
 * A user account, identified by its email address. Only a hash of the password is kept.
 */
public class User {

    private final String name;
    private final String email;
    private final String password;

    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** Returns the stored password hash (never the password itself). */
    public String getPassword() {
        return password;
    }

    /**
     * Checks whether a typed password is this user's password.
     * @param typedPassword the password as typed at login
     * @return true if it matches
     */
    public boolean checkPassword(String typedPassword) {
        return PasswordHasher.matches(typedPassword, password);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof User)) {
            return false;
        }
        return email.equals(((User) other).email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
