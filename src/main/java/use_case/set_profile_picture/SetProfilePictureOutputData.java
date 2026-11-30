package use_case.set_profile_picture;

public class SetProfilePictureOutputData {
    private final String profilePicturePath;

    public SetProfilePictureOutputData(String profilePicturePath) {
        this.profilePicturePath = profilePicturePath;
    }

    public String getProfilePicturePath() {
        return profilePicturePath;
    }
}