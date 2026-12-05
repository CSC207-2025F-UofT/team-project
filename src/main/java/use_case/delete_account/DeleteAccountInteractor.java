package use_case.delete_account;

import entities.User;
import use_case.EmptyFieldsMessage;

import java.util.ArrayList;
import java.util.List;

/**
 * The Delete Account Interactor. The user must type their username and password
 * before their account and passport are deleted.
 */
public class DeleteAccountInteractor implements DeleteAccountInputBoundary {

    private final DeleteAccountUserDataAccessInterface userDataAccessObject;
    private final DeleteAccountPassportDataAccessInterface passportDataAccessObject;
    private final DeleteAccountOutputBoundary presenter;

    /**
     * Creates the Delete Account interactor.
     *
     * @param userDataAccessObject checks and deletes the account
     * @param passportDataAccessObject deletes the account's passport
     * @param presenter shows the result of the deletion
     */
    public DeleteAccountInteractor(DeleteAccountUserDataAccessInterface userDataAccessObject,
                                   DeleteAccountPassportDataAccessInterface passportDataAccessObject,
                                   DeleteAccountOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteAccountInputData inputData) {
        final String currentUsername = inputData.getCurrentUsername();
        final String enteredUsername = inputData.getEnteredUsername();
        final String password = inputData.getPassword();

        final List<String> emptyFields = new ArrayList<>();
        if ("".equals(enteredUsername)) {
            emptyFields.add("Username");
        }
        if ("".equals(password)) {
            emptyFields.add("Password");
        }

        final User user = userDataAccessObject.get(currentUsername);

        if (!emptyFields.isEmpty()) {
            presenter.prepareFailView(EmptyFieldsMessage.of(emptyFields));
        }
        else if (user == null || !enteredUsername.equals(currentUsername)
                || !password.equals(user.getPassword())) {
            presenter.prepareFailView("Incorrect username or password.");
        }
        else if (!inputData.isConfirmed()) {
            presenter.prepareConfirmView();
        }
        else {
            passportDataAccessObject.deletePassport(user.getUserId());
            userDataAccessObject.delete(currentUsername);
            userDataAccessObject.setCurrentUsername(null);
            presenter.prepareSuccessView(new DeleteAccountOutputData(currentUsername));
        }
    }
}