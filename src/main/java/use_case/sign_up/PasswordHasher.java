package use_case.sign_up;

/**
 * Defines operations for hashing and verifying user passwords.
 */
public interface PasswordHasher {
  String hash(String password);

  boolean verify(String password, String storedHash);
}
