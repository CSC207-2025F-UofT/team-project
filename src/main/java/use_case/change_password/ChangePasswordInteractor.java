package use_case.change_password;

import entity.User;
import entity.UserFactory;

/**
 * The Change Password Interactor.
 */
public class ChangePasswordInteractor implements ChangePasswordInputBoundary {
    private final ChangePasswordUserDataAccessInterface userDataAccessObject;
    private final ChangePasswordOutputBoundary userPresenter;
    private final UserFactory userFactory;

    public ChangePasswordInteractor(ChangePasswordUserDataAccessInterface changePasswordDataAccessInterface,
                                    ChangePasswordOutputBoundary changePasswordOutputBoundary,
                                    UserFactory userFactory) {
        this.userDataAccessObject = changePasswordDataAccessInterface;
        this.userPresenter = changePasswordOutputBoundary;
        this.userFactory = userFactory;
    }

    @Override
    public void execute(ChangePasswordInputData changePasswordInputData) {
        if ("".equals(changePasswordInputData.getPassword())) {
            userPresenter.prepareFailView("New password cannot be empty");
        }
        else {
            User existingUser =
                    userDataAccessObject.get(changePasswordInputData.getUsername());

            User updatedUser = userFactory.createExistingUser(
                    existingUser.getId(),
                    existingUser.getName(),
                    changePasswordInputData.getPassword());

            userDataAccessObject.changePassword(updatedUser);

            final ChangePasswordOutputData changePasswordOutputData = new ChangePasswordOutputData(updatedUser.getName());
            userPresenter.prepareSuccessView(changePasswordOutputData);
        }
    }
}
