package use_case.authentication;

/**
 * Verifies a password against a stored password hash.
 */
public interface PasswordVerifier {

    /**
     * Checks whether the password matches the stored hash.
     *
     * @param password the password entered by the user
     * @param storedHash the stored password hash
     * @return true if the password matches
     */
    boolean matches(String password, String storedHash);
}