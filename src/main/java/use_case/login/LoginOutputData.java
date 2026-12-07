package use_case.login;

public class LoginOutputData {
    private final String username;
    private final int tBucks;
    private final boolean isAdmin;

    public LoginOutputData(String username, int tBucks, boolean isAdmin) {
        this.username = username;
        this.tBucks = tBucks;
        this.isAdmin = isAdmin;
    }

    public String getUsername() {return username;}
    public int getTBucks() {return tBucks;}
    public boolean getIsAdmin() { return isAdmin; }
}