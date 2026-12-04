package data_access;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import use_case.authentication.PasswordHasher;

/**
 * Creates and verifies password hashes.
 */
public class Pbkdf2PasswordHasher implements PasswordHasher {

    @Override
    public String hash(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return "v1$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(
                derive(password, salt));
    }

    @Override
    public boolean matches(String password, String storedHash) {
        if (password == null || password.isEmpty()
                || storedHash == null || storedHash.length() > 128) {
            return false;
        }

        byte[] salt;
        byte[] expected;

        try {
            String[] parts = storedHash.split("\\$", -1);
            if (parts.length != 3 || !"v1".equals(parts[0])) {
                return false;
            }

            salt = Base64.getDecoder().decode(parts[1]);
            expected = Base64.getDecoder().decode(parts[2]);
        }
        catch (IllegalArgumentException exception) {
            return false;
        }

        if (salt.length != 16 || expected.length != 32) {
            return false;
        }

        return MessageDigest.isEqual(
                expected, derive(password, salt));
    }

    private byte[] derive(String password, byte[] salt) {
        char[] characters = password.toCharArray();
        PBEKeySpec specification =
                new PBEKeySpec(characters, salt, 600_000, 256);

        try {
            return SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(specification)
                    .getEncoded();
        }
        catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Password processing failed.", exception);
        }
        finally {
            specification.clearPassword();
            Arrays.fill(characters, '\0');
        }
    }
}