package UseCases.EditUserProfile;

import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UseCaseManager;
import DataAccess.UserProfileDataAccessInterface;

import java.sql.SQLException;

public class EditUserProfileInteractor implements EditUserProfileInputBoundary {
    private final UserProfileDataAccessInterface profileDataAccessObject;
    private final EditUserProfileOutputBoundary profilePresenter;

    public EditUserProfileInteractor(UserProfileDataAccessInterface profileDataAccessObject,
                                    EditUserProfileOutputBoundary profileOutputBoundary) {
        this.profileDataAccessObject = profileDataAccessObject;
        this.profilePresenter = profileOutputBoundary;
    }

    @Override
    public void execute(EditUserProfileInputData profileInputData) {
        final User user = UseCaseManager.getInstance().getCurrentUser();
        if (user == null || user.getUserProfile() == null) {
            profilePresenter.prepareFailView("There is no current user profile to update.");
        } else {
            final String validationError = getValidationError(profileInputData);
            if (validationError != null) {
                profilePresenter.prepareFailView(validationError);
            } else {
                updateProfile(user, profileInputData);
            }
        }
    }

    private String getValidationError(EditUserProfileInputData profileInputData) {
        if (isBlank(profileInputData.getFirstName())) {
            return "First name is required.";
        }
        if (isBlank(profileInputData.getLastName())) {
            return "Last name is required.";
        }
        if (profileInputData.getAge() == null) {
            return "Age is required.";
        }
        if (profileInputData.getAge() < 0) {
            return "Enter a valid age.";
        }
        if (isBlank(profileInputData.getOccupation())) {
            return "Occupation is required.";
        }
        return null;
    }

    private void updateProfile(User user, EditUserProfileInputData profileInputData) {
        final UserProfile profile = user.getUserProfile();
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
            final EditUserProfileOutputData profileOutputData = new EditUserProfileOutputData(
                    profile.getFirstName(),
                    profile.getLastName(),
                    profile.getAge(),
                    profile.getGender(),
                    profile.getOccupation(),
                    profile.getBiography(),
                    profile.getContactUrl(),
                    profile.getProfilePictureUrl(),
                    profile.getSpotifyUserId());
            profilePresenter.prepareSuccessView(profileOutputData);
        } catch (SQLException e) {
            profilePresenter.prepareFailView("Unable to update user profile.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
