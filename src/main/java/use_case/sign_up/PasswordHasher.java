package use_case.sign_up;

public interface PasswordHasher {
    String hash(String password);
}
