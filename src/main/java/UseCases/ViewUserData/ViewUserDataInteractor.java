package UseCases.ViewUserData;

import Entities.Organization;
import Entities.User;
import Entities.Department;
import Entities.UserProfile;
import DataAccess.UserDataAccessInterface;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserQuestionnaireData;

import java.util.Optional;
import java.util.HashMap;
import java.util.Set;
import java.util.Collection;
import java.sql.SQLException;

public class ViewUserDataInteractor implements ViewUserDataInputBoundary{
    private final String username;

    private final UserDataAccessInterface userDataAccessObject;

    private final ViewUserDataOutputBoundary presenter;

    public ViewUserDataInteractor(String username, UserDataAccessInterface userDataAccessObject, ViewUserDataOutputBoundary presenter) {
        this.username = username;
        this.userDataAccessObject = userDataAccessObject;
        this.presenter = presenter;
    }

    @Override 
    public void execute() {
        Optional<User> optUser;
        try {
            optUser = userDataAccessObject.findByUsername(username);
        } catch (SQLException e) {
            optUser = Optional.empty();
        }

        if (optUser.isEmpty()) {
            presenter.prepareFailView(username + ": Account does not exist.");
        } else {
            final User user = optUser.orElseThrow();

            final String organizationName = user.getOrganization().getName();
            
            final HashMap<String, Department> departments = user.getDepartments();
            final Set<String> departmentNames = departments.keySet();
            
            final HashMap<String, Object> questionnaireDataMap = UseCaseManager.getInstance().getUserContainer(username).
                getUserQuestionnaireData().getData();
            final Object workHabit = questionnaireDataMap.get("workHabit"); 
            final Object favDrink = questionnaireDataMap.get("favDrink"); 
            final Object eveningHabit = questionnaireDataMap.get("eveningHabit"); 
            final Object favConvo = questionnaireDataMap.get("favConvo"); 
            final Object favDestination = questionnaireDataMap.get("favDestination"); 
            final Object sleepHabit = questionnaireDataMap.get("sleepHabit"); 
            final Object milkCereal = questionnaireDataMap.get("milkCereal"); 

            final UserProfile profile = user.getUserProfile();
        
            final boolean editable;
            if (username == UseCaseManager.getInstance().getCurrentUser().getUsername()) {  // profile belongs to current user
                editable = true;
            } else {
                editable = false;
            }

            final ViewUserDataOutputData outputData = new ViewUserDataOutputData(profile.getFirstName(), profile.getLastName(), 
                profile.getAge(), profile.getGender(), profile.getOccupation(), profile.getBiography(), profile.getContactUrl(), 
                profile.getProfilePictureUrl(), editable, organizationName, departmentNames, workHabit, favDrink, eveningHabit, favConvo,
                favDestination, sleepHabit, milkCereal);
            presenter.prepareSuccessView(outputData);
        }
    }
}