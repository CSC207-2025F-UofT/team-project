package use_case.register;

public class PendingRegistration {

    private String salt;
    private String passwordHash;
    private String username;
    private String email;
    private String userIDHash;

    public void setData(String email, String username, String salt, String passwordHash, String userIDHash) {
        this.email = email;
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
        this.userIDHash = userIDHash;
    }

    public String getUserID(){
        return userIDHash;
    }

    public String getEmail(){
        return email;
    }

    public String getSalt(){
        return salt;
    }

    public String getPasswordHash(){
        return passwordHash;
    }

    public String getUsername(){
        return username;
    }

    public void clear(){
        email = null;
        passwordHash = null;
        salt = null;
        username = null;
    }
}
