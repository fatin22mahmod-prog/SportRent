package sportrent.user.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    // ==========================================
    // PASSWORD SECURITY SETTINGS
    // ==========================================

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private static final String ALGORITHM =
            "PBKDF2WithHmacSHA256";

    private static final SecureRandom RANDOM =
            new SecureRandom();

    // ==========================================
    // PRIVATE CONSTRUCTOR
    // ==========================================

    private PasswordUtil() {
    }

    // ==========================================
    // GENERATE RANDOM SALT
    // ==========================================

    private static byte[] generateSalt() {

        byte[] salt = new byte[SALT_LENGTH];

        RANDOM.nextBytes(salt);

        return salt;
    }

    // ==========================================
    // GENERATE PASSWORD HASH
    // ==========================================

    private static byte[] generateHash(
            String password,
            byte[] salt,
            int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing failed.", e
            );

        } finally {

            spec.clearPassword();
        }
    }

    // ==========================================
    // HASH PASSWORD FOR REGISTRATION
    // ==========================================

    public static String hashPassword(String password) {

        if (password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        byte[] salt = generateSalt();

        byte[] hash = generateHash(
                password,
                salt,
                ITERATIONS
        );

        String encodedSalt =
                Base64.getEncoder().encodeToString(salt);

        String encodedHash =
                Base64.getEncoder().encodeToString(hash);

        return ITERATIONS + ":" +
                encodedSalt + ":" +
                encodedHash;
    }

    // ==========================================
    // VERIFY PASSWORD DURING LOGIN
    // ==========================================

    public static boolean verifyPassword(
            String password,
            String storedHash) {

        if (password == null || storedHash == null) {

            return false;
        }

        try {

            String[] parts = storedHash.split(":", -1);

            if (parts.length != 3) {

                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            if (iterations < 1 || iterations > 2000000) {

                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(parts[1]);

            byte[] originalHash =
                    Base64.getDecoder().decode(parts[2]);

            if (salt.length != SALT_LENGTH ||
                    originalHash.length != KEY_LENGTH / 8) {

                return false;
            }

            byte[] newHash = generateHash(
                    password,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(
                    originalHash,
                    newHash
            );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }
}