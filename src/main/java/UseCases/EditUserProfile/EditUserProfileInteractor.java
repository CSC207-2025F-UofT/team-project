package UseCases.EditUserProfile;

import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UseCaseManager;
import DataAccess.UserProfileDataAccessInterface;

import java.sql.SQLException;

public class EditUserProfileInteractor implements EditUserProfileInputBoundary {
    private final UserProfileDataAccessInterface profileDataAccessObject;
    private final EditUserProfileOutputBoundary profilePresenter;

    private final User user = UseCaseManager.getInstance().getCurrentUser();
    private final UserProfile profile = user.getUserProfile();

    public EditUserProfileInteractor(UserProfileDataAccessInterface profileDataAccessObject,
                                    EditUserProfileOutputBoundary profileOutputBoundary) {
        this.profileDataAccessObject = profileDataAccessObject;
        this.profilePresenter = profileOutputBoundary;
    }

    @Override
    public void execute(EditUserProfileInputData profileInputData) {
        if ("".equals(profileInputData.getFirstName())) {
            profilePresenter.prepareFailView("First name is required.");
        }
        if ("".equals(profileInputData.getLastName())) {
            profilePresenter.prepareFailView("Last name is required.");
        }

        if (profileInputData.getAge() == null) {
            profilePresenter.prepareFailView("Age is required.");
        }
        else if (!(profileInputData.getAge() instanceof Integer) || profileInputData.getAge() < 0) {
            profilePresenter.prepareFailView("Enter a valid age.");
        }

        if ("".equals(profileInputData.getOccupation())) {
            profilePresenter.prepareFailView("Occupation is required.");
        }

        profile.setFirstName(profileInputData.getFirstName());
        profile.setLastName(profileInputData.getLastName());
        profile.setAge(profileInputData.getAge());
        profile.setGender(profileInputData.getGender());
        profile.setOccupation(profileInputData.getOccupation());
        profile.setBiography(profileInputData.getBiography());
        profile.setContactUrl(profileInputData.getContactUrl());
        profile.setProfilePictureUrl(profileInputData.getProfilePictureUrl());
    
        try {
            profileDataAccessObject.update(user.getUsername(), profile);
        } catch (SQLException e) {
            profilePresenter.prepareFailView("Unable to update user profile.");
            return;
        }

        final EditUserProfileOutputData profileOutputData = new EditUserProfileOutputData(profile.getFirstName(), 
            profile.getLastName(), profile.getAge(), profile.getGender(), profile.getOccupation(), profile.getBiography(),
            profile.getContactUrl(), profile.getProfilePictureUrl(), profile.getSpotifyUserId());
        // TODO: is this needed? profilePresenter.prepareSuccessView();
    }
}
