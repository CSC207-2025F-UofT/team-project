package use_case.set_profile_picture;

/** The picture the user chose. */
public class SetProfilePictureInputData {
  private final String profilePicturePath;

  /** Creates the input from the path of the chosen picture. */
  public SetProfilePictureInputData(String profilePicturePath) {
    this.profilePicturePath = profilePicturePath;
  }

  public String getProfilePicturePath() {
    return profilePicturePath;
  }
}