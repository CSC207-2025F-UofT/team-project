package support;

import entity.User;
import java.util.HashMap;
import java.util.Map;
import use_case.AccountStorageException;
import use_case.PasswordService;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Isolates interactor tests from real storage, cryptography, and Swing.
 */
public final class AccountTestData {
    private AccountTestData() {
    }

    public static final PasswordService PASSWORDS = new PasswordService() {
        public String hash(String password) {
            return "test:" + password;
        }

        public boolean matches(String password, String encoded) {
            return hash(password).equals(encoded);
        }
    };

    public static class Users implements LoginUserDataAccessInterface,
            SignupUserDataAccessInterface, LogoutUserDataAccessInterface {
        public final Map<String, User> records = new HashMap<>();
        public boolean failSave;
        public boolean failRead;
        private String current;

        public boolean existsByName(String name) {
            return records.containsKey(name);
        }

        public void save(User user) {
            if (failSave) {
                throw new AccountStorageException("Test failure", null);
            }
            records.put(user.getName(), user);
        }

        public User get(String name) {
            if (failRead) {
                throw new AccountStorageException("Test failure", null);
            }
            return records.get(name);
        }

        public String getCurrentUsername() {
            return current;
        }

        public void setCurrentUsername(String name) {
            current = name;
        }
    }
}
