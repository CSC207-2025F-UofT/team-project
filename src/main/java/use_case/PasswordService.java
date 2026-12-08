package use_case;

/**
 * Keeps the use cases independent of a particular password-encoding algorithm.
 */
public interface PasswordService {
    String hash(String password);

    boolean matches(String password, String encodedHash);
}
