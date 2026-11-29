package use_case.set_profile_picture;

public class SetProfilePictureInputData {
    private final String profilePicturePath;

    public SetProfilePictureInputData(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }
}