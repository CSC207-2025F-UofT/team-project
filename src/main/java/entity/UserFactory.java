package entity;

public class UserFactory {
    public User createNewUser(String username, String password) {
        return User.register(username, password);
    }
}
