package InterfaceAdapter.EditUserProfile;

import UseCases.EditUserProfile.EditUserProfileInputBoundary;
import UseCases.EditUserProfile.EditUserProfileInputData;

public class EditUserProfileController {
    private final EditUserProfileInputBoundary interactor;

    public EditUserProfileController(EditUserProfileInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String firstName, String lastName, Integer age, String gender, String occupation,
                        String biography, String contactUrl, String profilePictureUrl) {
        EditUserProfileInputData inputData = new EditUserProfileInputData(firstName, lastName, age, gender, occupation, biography, contactUrl, profilePictureUrl);
        interactor.execute(inputData);
    }
}
