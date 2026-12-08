package UseCases.SignUp;

import Entities.User;
import Entities.UserProfile;
import DataAccess.UserDataAccessInterface;
import DataAccess.UserProfileDataAccessInterface;

import java.util.Optional;
import java.sql.SQLException;

public class SignUpInteractor implements SignUpInputBoundary {
    private final UserDataAccessInterface userDataAccessObject;
    private final UserProfileDataAccessInterface userProfileDataAccessObject;
    private final SignUpOutputBoundary userPresenter;

    public SignUpInteractor(
            UserDataAccessInterface userDataAccessObject,
            UserProfileDataAccessInterface userProfileDataAccessObject,
            SignUpOutputBoundary signUpOutputBoundary) {
        this.userDataAccessObject = userDataAccessObject;
        this.userProfileDataAccessObject = userProfileDataAccessObject;
        this.userPresenter = signUpOutputBoundary;
    }

    @Override
    public void execute(SignUpInputData signUpInputData) {
        Optional<User> optUser;

        try {
        optUser = userDataAccessObject.findByUsername(signUpInputData.getUsername());
        } catch (SQLException e) {
           optUser = Optional.empty();
        }

        if (!optUser.isEmpty()) {
            userPresenter.prepareFailView("Username already exists.");
        }

        if ("".equals(signUpInputData.getUsername())) {
            userPresenter.prepareFailView("Username is required");
            return;
        }

        if (!signUpInputData.getPassword().equals(signUpInputData.getPasswordConfirm())) {
            userPresenter.prepareFailView("Passwords don't match.");
            return;
        }

        if ("".equals(signUpInputData.getPassword())) {
            userPresenter.prepareFailView("Password is required.");
            return;
        }
        if ("".equals(signUpInputData.getFirstName())) {
            userPresenter.prepareFailView("First name is required.");
            return;
        }
        if ("".equals(signUpInputData.getLastName())) {
            userPresenter.prepareFailView("Last name is required.");
            return;
        }

        if (signUpInputData.getAge() == null) {
            userPresenter.prepareFailView("Age is required.");
            return;
        }
        else if (!(signUpInputData.getAge() instanceof Integer) || signUpInputData.getAge() < 0) {
            userPresenter.prepareFailView("Enter a valid age.");
            return;
        }

        if ("".equals(signUpInputData.getOccupation())) {
            userPresenter.prepareFailView("Occupation is required.");
            return;
        }

        final UserProfile profile = UserProfile.UserProfileFactory(
                signUpInputData.getUsername(),
                signUpInputData.getFirstName(),
                signUpInputData.getLastName(),
                signUpInputData.getAge(),
                signUpInputData.getGender(),
                signUpInputData.getOccupation(),
                signUpInputData.getBiography(),
                signUpInputData.getContactUrl(),
                signUpInputData.getProfilePictureUrl(),
                null);
        
        final User user = User.UserFactory(signUpInputData.getUsername(), signUpInputData.getPassword(), profile);
        try {
            userDataAccessObject.create(user);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save user signup data.", e);
        }

        try {
            userProfileDataAccessObject.create(user.getUsername(), profile);
        } catch (SQLException e) {
            throw new RuntimeException("Could not save user profile signup data.", e);
        }

        final SignUpOutputData signUpOutputData = new SignUpOutputData(user.getUsername());
        userPresenter.prepareSuccessView(signUpOutputData);
        switchToJoinOrganizationView(user.getUsername());
    }

    @Override
    public void switchToJoinOrganizationView(String username) {
        userPresenter.switchToJoinOrganizationView(username);
    }
}
