package InterfaceAdapter.UserData;

import UseCases.EditUserProfile.EditUserProfileInputBoundary;
import UseCases.EditUserProfile.EditUserProfileInputData;
import UseCases.ViewUserData.ViewUserDataInputBoundary;
import UseCases.ViewUserData.ViewUserDataInputData;

public class UserDataController {
    private final ViewUserDataInputBoundary viewUserDataInteractor;
    private final EditUserProfileInputBoundary editUserProfileInteractor;
    private final UserDataViewModel userDataViewModel;

    public UserDataController(
            ViewUserDataInputBoundary viewUserDataInteractor,
            EditUserProfileInputBoundary editUserProfileInteractor,
            UserDataViewModel userDataViewModel) {
        this.viewUserDataInteractor = viewUserDataInteractor;
        this.editUserProfileInteractor = editUserProfileInteractor;
        this.userDataViewModel = userDataViewModel;
    }

    public void execute(String username) {
        viewUserDataInteractor.execute(new ViewUserDataInputData(username));
    }

    public void saveProfile(
            String firstName,
            String lastName,
            Integer age,
            String gender,
            String occupation,
            String biography,
            String contactUrl,
            String profilePictureUrl) {
        if (!userDataViewModel.getState().isEditable()) {
            throw new IllegalStateException("Only the current user's profile can be edited.");
        }

        editUserProfileInteractor.execute(new EditUserProfileInputData(
                firstName,
                lastName,
                age,
                gender,
                occupation,
                biography,
                contactUrl,
                profilePictureUrl));
    }
}
