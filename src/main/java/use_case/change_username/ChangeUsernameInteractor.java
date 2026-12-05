package use_case.change_username;

import entities.User;
import use_case.EmptyFieldsMessage;

import java.util.List;

/**
 * The Change Username Interactor. The user ID stays the same, so the
 * user's passport is unaffected.
 */
public class ChangeUsernameInteractor implements ChangeUsernameInputBoundary {

    private final ChangeUsernameUserDataAccessInterface userDataAccessObject;
    private final ChangeUsernameOutputBoundary presenter;

    /**
     * Creates the Change Username interactor.
     *
     * @param userDataAccessObject checks and saves the account's username
     * @param presenter shows the result of the change
     */
    public ChangeUsernameInteractor(ChangeUsernameUserDataAccessInterface userDataAccessObject,
                                    ChangeUsernameOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChangeUsernameInputData inputData) {
        final String currentUsername = inputData.getCurrentUsername();
        final String newUsername = inputData.getNewUsername();

        if ("".equals(newUsername)) {
            presenter.prepareFailView(EmptyFieldsMessage.of(List.of("New Username")));
        }
        else if (newUsername.equals(currentUsername)) {
            presenter.prepareFailView("That's already your username.");
        }
        else if (userDataAccessObject.existsByName(newUsername)) {
            presenter.prepareFailView("Username is already taken.");
        }
        else {
            final User user = userDataAccessObject.get(currentUsername);
            user.setUserName(newUsername);
            userDataAccessObject.updateUsername(currentUsername, user);
            userDataAccessObject.setCurrentUsername(newUsername);
            presenter.prepareSuccessView(new ChangeUsernameOutputData(newUsername));
        }
    }
}