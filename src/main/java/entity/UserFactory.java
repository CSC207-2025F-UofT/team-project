package entity;

/**
 * Factory for creating User objects
 */
public class UserFactory {
    public User createUser(String username,
                           String password,
                           String email,
                           Boolean admin) {
        return new User(username, password, email, admin);
    }
}
