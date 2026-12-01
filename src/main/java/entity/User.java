package entity;

public class User {
    private String userID;
    private String username;
    private String passwordHash;
    private String email;
    private String salt;

    public User(String userID, String username, String passwordHash, String email, String salt) {
        this.userID = userID;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.salt = salt;
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void changeEmail(String email) {
        this.email = email;
    }

    public void changeSalt(String salt){
        this.salt = salt;
    }

    public void changeUsername(String username) {
        this.username = username;
    }

    public String getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public String getSalt() {
        return salt;
    }
}
