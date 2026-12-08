package entity;

public class UserFactory {

    public User create(String userID, String username, String passwordHash, String email, String salt){
        return new User(userID, username, passwordHash, email, salt);
    }
}
