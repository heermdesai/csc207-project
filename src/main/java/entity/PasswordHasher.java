package entity;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Turns a password into a hash that can be stored safely, and checks a typed password against it.
 *
 * <p>A hash can't be turned back into the password, so anyone who reads the stored value
 * (in users.csv or in Supabase) still doesn't know the password. Each password gets its own
 * random salt, so two people with the same password get different hashes.</p>
 *
 * <p>Stored format: pbkdf2$iterations$salt$hash (salt and hash in Base64).</p>
 */
public final class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "pbkdf2";
    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    // A stored hash looks like pbkdf2$iterations$salt$hash: 4 parts
    private static final int PARTS = 4;
    private static final int ITERATIONS_PART = 1;
    private static final int SALT_PART = 2;
    private static final int HASH_PART = 3;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /**
     * Hashes a password with a new random salt.
     * @param password the password as typed
     * @return the value to store
     */
    public static String hash(String password) {
        final byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        final byte[] hash = pbkdf2(password, salt, ITERATIONS);
        final Base64.Encoder base64 = Base64.getEncoder();
        return PREFIX + "$" + ITERATIONS + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(hash);
    }

    /**
     * Checks a typed password against a stored hash.
     * @param password the password as typed
     * @param stored a value made by hash()
     * @return true if the password is the one that was hashed
     */
    public static boolean matches(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        final String[] parts = stored.split("\\$");
        if (parts.length != PARTS || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            final int iterations = Integer.parseInt(parts[ITERATIONS_PART]);
            final byte[] salt = Base64.getDecoder().decode(parts[SALT_PART]);
            final byte[] expected = Base64.getDecoder().decode(parts[HASH_PART]);
            // isEqual takes the same time whether the first byte or the last byte differs,
            // so timing can't leak how close a guess was
            return MessageDigest.isEqual(expected, pbkdf2(password, salt, iterations));
        }
        catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        final PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        }
        catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Password hashing is not available", ex);
        }
        finally {
            spec.clearPassword();
        }
    }
}
