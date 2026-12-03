package entity;

public class UserFactory {
    public User createNewUser(String username) {
        return User.register(username);
    }
}
