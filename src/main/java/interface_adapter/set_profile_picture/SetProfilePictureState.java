package interface_adapter.set_profile_picture;

/** The result of the last Set Profile Picture attempt. */
public class SetProfilePictureState {
  private String profilePicturePath;
  private String errorMessage;

  /** The new picture's file path. */
  public String getProfilePicturePath() {
    return profilePicturePath;
  }

  public void setProfilePicturePath(String profilePicturePath) {
    this.profilePicturePath = profilePicturePath;
  }

  /** The error to show, or null if changing the picture worked. */
  public String getErrorMessage() {
    return errorMessage;
  }

  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}