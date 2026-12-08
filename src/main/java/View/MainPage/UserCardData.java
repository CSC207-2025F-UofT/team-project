package View.MainPage;

public class UserCardData {
    private final String username;
    private final String displayName;

    public UserCardData(String username, String displayName) {
        this.username = username;
        this.displayName = displayName;
    }

    public String getUsername() {return username;}
    public String getDisplayName() {return displayName;}
}
