package use_case.register;

public class PendingRegistration {

    private String salt;
    private String passwordHash;
    private String username;
    private String email;

    public void setData(String email, String username, String salt, String passwordHash){
        this.email = email;
        this.username = username;
        this.salt = salt;
        this.passwordHash = passwordHash;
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
