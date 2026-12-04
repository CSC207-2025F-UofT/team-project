package use_case.authentication;

/**
 * Hashes passwords for storage and verifies them during login.
 */
public interface PasswordHasher extends PasswordVerifier {

    /**
     * Creates a salted password hash for storage.
     *
     * @param password the password to hash
     * @return the encoded hash, including its salt and parameters
     */
    String hash(String password);
}