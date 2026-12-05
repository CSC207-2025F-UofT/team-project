package use_case.change_password;

import entities.User;
import use_case.EmptyFieldsMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * The Change Password Interactor. The user must enter their current password
 * correctly before the new one is saved.
 */
public class ChangePasswordInteractor implements ChangePasswordInputBoundary {

    private final ChangePasswordUserDataAccessInterface userDataAccessObject;
    private final ChangePasswordOutputBoundary presenter;

    /**
     * Creates the Change Password interactor.
     *
     * @param userDataAccessObject checks and saves the account's password
     * @param presenter shows the result of the change
     */
    public ChangePasswordInteractor(ChangePasswordUserDataAccessInterface userDataAccessObject,
                                    ChangePasswordOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChangePasswordInputData inputData) {
        final String currentPassword = inputData.getCurrentPassword();
        final String newPassword = inputData.getNewPassword();
        final String repeatNewPassword = inputData.getRepeatNewPassword();

        final List<String> emptyFields = new ArrayList<>();
        if ("".equals(currentPassword)) {
            emptyFields.add("Current Password");
        }
        if ("".equals(newPassword)) {
            emptyFields.add("New Password");
        }
        if ("".equals(repeatNewPassword)) {
            emptyFields.add("Confirm Password");
        }

        final User user = userDataAccessObject.get(inputData.getUsername());

        if (!emptyFields.isEmpty()) {
            presenter.prepareFailView(EmptyFieldsMessage.of(emptyFields));
        }
        else if (user == null || !currentPassword.equals(user.getPassword())) {
            presenter.prepareFailView("Incorrect current password.");
        }
        else if (!newPassword.equals(repeatNewPassword)) {
            presenter.prepareFailView("Passwords don't match.");
        }
        else {
            user.setPassword(newPassword);
            userDataAccessObject.save(user);
            presenter.prepareSuccessView(new ChangePasswordOutputData(user.getUserName()));
        }
    }
}