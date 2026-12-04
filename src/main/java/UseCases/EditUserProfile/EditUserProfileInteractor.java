package UseCases.EditUserProfile;

import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UseCaseManager;

import java.sql.SQLException;

import DataAccess.UserDataAccessInterface;

public class EditUserProfileInteractor implements EditUserProfileInputBoundary {
    private final UserDataAccessInterface userDataAccessObject;
    private final EditUserProfileOutputBoundary profilePresenter;

    private final User user = UseCaseManager.getInstance().getCurrentUser();
    private final UserProfile profile = user.getUserProfile();

    public EditUserProfileInteractor(UserDataAccessInterface userDataAccessObject,
                                    EditUserProfileOutputBoundary profileOutputBoundary, UserProfile profile) {
        this.userDataAccessObject = userDataAccessObject;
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
            userDataAccessObject.update(user.getUsername(), user);
        } catch (SQLException e) {
            profilePresenter.prepareFailView("Unable to update user profile.");
            return;
        }

        final EditUserProfileOutputData profileOutputData = new EditUserProfileOutputData(profile.getFirstName(), 
            profile.getLastName(), profile.getAge(), profile.getGender(), profile.getOccupation(), profile.getBiography(),
            profile.getContactUrl(), profile.getProfilePictureUrl());
        profilePresenter.prepareSuccessView(profileOutputData);
    }
}
