package use_case.set_profile_picture;

/** The result of setting a profile picture. */
public class SetProfilePictureOutputData {
  private final String profilePicturePath;

  /** Creates the result from the path of the saved picture. */
  public SetProfilePictureOutputData(String profilePicturePath) {
    this.profilePicturePath = profilePicturePath;
  }

  public String getProfilePicturePath() {
    return profilePicturePath;
  }
}