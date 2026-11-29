package use_case.view_profile;

public class ViewProfileOutputData {
    private final String username;
    private final String profilePicturePath;
    private final int level;
    private final int exp;
    private final int expToNextLevel;

    public ViewProfileOutputData(String username, String profilePicturePath,
                                 int level, int exp, int expToNextLevel) {
        this.username = username;
        this.profilePicturePath = profilePicturePath;
        this.level = level;
        this.exp = exp;
        this.expToNextLevel = expToNextLevel;
    }

    public String getUsername() {
        return username;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }

    public int getLevel() {
        return level;
    }

    public int getExp() {
        return exp;
    }

    public int getExpToNextLevel() {
        return expToNextLevel;
    }
}