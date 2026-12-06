package interface_adapter.view_profile;

/** What the profile card at the top of Home should show. */
public class ViewProfileState {
  private String username = "";
  private String profilePicturePath;
  private int level = 1;
  private int expIntoLevel;
  private int expPerLevel = 1;
  private String errorMessage;

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  /** The picture's file path, or null to show the placeholder picture. */
  public String getProfilePicturePath() {
    return profilePicturePath;
  }

  public void setProfilePicturePath(String profilePicturePath) {
    this.profilePicturePath = profilePicturePath;
  }

  public int getLevel() {
    return level;
  }

  public void setLevel(int level) {
    this.level = level;
  }

  /** How much exp the user has inside the current level, e.g. 40. */
  public int getExpIntoLevel() {
    return expIntoLevel;
  }

  public void setExpIntoLevel(int expIntoLevel) {
    this.expIntoLevel = expIntoLevel;
  }

  /** How much exp a whole level takes, e.g. 300. */
  public int getExpPerLevel() {
    return expPerLevel;
  }

  public void setExpPerLevel(int expPerLevel) {
    this.expPerLevel = expPerLevel;
  }

  /** The error to show, or null if loading worked. */
  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}