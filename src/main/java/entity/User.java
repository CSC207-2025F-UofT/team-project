package entity;

// Entity User represents a user account
public class User {
    private final String username;
    private final String password;
    private final String email;
    private boolean admin;

    private int tBucks = 500;
    private int totalPredictions = 0;
    private int successfulPredictions = 0;

    public User(String username, String password, String email, boolean admin) {
        if (username == null || username.isEmpty()){
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (password == null || password.isEmpty()){
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        if (email == null || email.isEmpty()){
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        // If ALL arguments are valid so-far, initialize user account
        this.username = username;
        this.password = password;
        this.email = email;
        this.admin = admin;
    }

    public String getUsername() {return username;}
    public String getPassword() {return password;}
    public String getEmail() {return email;}
    public boolean isAdmin() {return admin;}
    public int getTBucks() {return tBucks;}
    public void setTBucks(int tBucks) {this.tBucks = tBucks;}
}
