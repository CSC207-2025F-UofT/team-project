package entity;

/**
 * Creates accounts after the signup use case has encoded the password.
 */
public class UserFactory {
    public User create(String name, String passwordHash) {
        return new User(name, passwordHash);
    }
}
