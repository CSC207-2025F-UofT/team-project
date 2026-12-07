package uses.saveUser;

/** The result of a successful save. */
public final class SaveUserOutputData {
    private final String username;

    public SaveUserOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
