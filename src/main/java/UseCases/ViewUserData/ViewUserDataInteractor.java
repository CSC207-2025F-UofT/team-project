package UseCases.ViewUserData;

import DataAccess.UserDataAccessInterface;
import Entities.User;
import Entities.UserProfile;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;

import java.sql.SQLException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class ViewUserDataInteractor implements ViewUserDataInputBoundary {
    private final UserDataAccessInterface userDataAccessObject;
    private final ViewUserDataOutputBoundary presenter;

    public ViewUserDataInteractor(
            UserDataAccessInterface userDataAccessObject,
            ViewUserDataOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewUserDataInputData inputData) {
        final String username = inputData.getUsername();
        try {
            Optional<User> optUser = userDataAccessObject.findByUsername(username);
            if (optUser.isEmpty()) {
                presenter.prepareFailView(username + ": Account does not exist.");
            } else {
                prepareUserData(username, optUser.get());
            }
        } catch (SQLException e) {
            presenter.prepareFailView("Unable to load user data.");
        }
    }

    private void prepareUserData(String username, User user) {
        final UserProfile profile = user.getUserProfile();
        if (profile == null) {
            presenter.prepareFailView(username + ": Profile data is unavailable.");
        } else {
            final UserContainer userContainer = UseCaseManager.getInstance().getUserContainer(username);
            if (userContainer == null || userContainer.getUserQuestionnaireData() == null) {
                presenter.prepareFailView(username + ": Questionnaire data is unavailable.");
            } else {
                final String organizationName = user.getOrganization() == null
                        ? null
                        : user.getOrganization().getName();
                final Set<String> departmentNames = user.getOrganization() == null
                        ? Collections.emptySet()
                        : new HashSet<>(user.getDepartments().keySet());
                final Map<String, Object> questionnaireDataMap =
                        userContainer.getUserQuestionnaireData().getData();
                final User currentUser = UseCaseManager.getInstance().getCurrentUser();
                final boolean editable = currentUser != null
                        && Objects.equals(username, currentUser.getUsername());

                final ViewUserDataOutputData outputData = new ViewUserDataOutputData(
                        profile.getFirstName(),
                        profile.getLastName(),
                        profile.getAge(),
                        profile.getGender(),
                        profile.getOccupation(),
                        profile.getBiography(),
                        profile.getContactUrl(),
                        profile.getProfilePictureUrl(),
                        editable,
                        organizationName,
                        departmentNames,
                        questionnaireDataMap.get("workHabit"),
                        questionnaireDataMap.get("favDrink"),
                        questionnaireDataMap.get("eveningHabit"),
                        questionnaireDataMap.get("favConvo"),
                        questionnaireDataMap.get("favDestination"),
                        questionnaireDataMap.get("sleepHabit"),
                        questionnaireDataMap.get("milkCereal"));
                presenter.prepareSuccessView(outputData);
            }
        }
    }
}