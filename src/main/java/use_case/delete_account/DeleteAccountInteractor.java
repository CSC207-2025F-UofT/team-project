package use_case.delete_account;

import entities.User;
import use_case.EmptyFieldsMessage;

import java.util.List;

/**
 * The Delete Account Interactor. The user must enter their password before
 * their account and passport are deleted.
 */
public class DeleteAccountInteractor implements DeleteAccountInputBoundary {

    private final DeleteAccountUserDataAccessInterface userDataAccessObject;
    private final DeleteAccountPassportDataAccessInterface passportDataAccessObject;
    private final DeleteAccountOutputBoundary presenter;

    public DeleteAccountInteractor(DeleteAccountUserDataAccessInterface userDataAccessObject,
                                   DeleteAccountPassportDataAccessInterface passportDataAccessObject,
                                   DeleteAccountOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteAccountInputData inputData) {
        final String username = inputData.getUsername();
        final String password = inputData.getPassword();
        final User user = userDataAccessObject.get(username);

        if ("".equals(password)) {
            presenter.prepareFailView(EmptyFieldsMessage.of(List.of("Password")));
        }
        else if (user == null || !password.equals(user.getPassword())) {
            presenter.prepareFailView("Incorrect password.");
        }
        else {
            passportDataAccessObject.deletePassport(user.getUserId());
            userDataAccessObject.delete(username);
            userDataAccessObject.setCurrentUsername(null);
            presenter.prepareSuccessView(new DeleteAccountOutputData(username));
        }
    }
}