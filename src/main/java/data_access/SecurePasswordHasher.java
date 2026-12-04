package data_access;

import use_case.sign_up.PasswordHasher;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.security.MessageDigest;

public class SecurePasswordHasher implements PasswordHasher {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private  static final int SALT_LENGTH = 16;

    @Override
    public String hash(String password){
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":"  + Base64.getEncoder().encodeToString(hash);

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failed.", e);
        } finally {
            spec.clearPassword();
        }
    }

    @Override
    public boolean verify(String password, String storedHash){
        if (password == null || storedHash == null){
            return false;
        }

        PBEKeySpec spec = null;

        try {
            String[] parts = storedHash.split(":");

            if (parts.length != 3){
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

            if ((iterations != 60000 && iterations != ITERATIONS)
                    || salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            spec = new PBEKeySpec(password.toCharArray(), salt, iterations, expectedHash.length * 8);

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (GeneralSecurityException| IllegalArgumentException e){
            return false;
        } finally {
            if (spec != null) {
                spec.clearPassword();
            }
        }
    }

}
