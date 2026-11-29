package entity;

/**
 * Factory for creating CommonUser objects.
 */
public class UserFactory {

    public User createNewUser(String name, String password) {
        return new User(name, password);
    }

    public User createExistingUser(String id, String name, String password) {
        return new User(id, name, password);
    }
}
