package use_case.delete_stamp;

import entities.DishStamp;
import entities.Passport;
import entities.User;

/**
 * The Delete Stamp use case: removes one stamp from the user's passport and saves it.
 */
public class DeleteStampInteractor implements DeleteStampInputBoundary {

    private final DeleteStampUserDataAccessInterface userDataAccessObject;
    private final DeleteStampDataAccessInterface passportDataAccessObject;
    private final DeleteStampOutputBoundary presenter;

    /**
     * Creates the Delete Stamp interactor.
     *
     * @param userDataAccessObject finds the user
     * @param passportDataAccessObject loads and saves their passport
     * @param presenter shows the result
     */
    public DeleteStampInteractor(DeleteStampUserDataAccessInterface userDataAccessObject,
                                 DeleteStampDataAccessInterface passportDataAccessObject,
                                 DeleteStampOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteStampInputData inputData) {
        final User user = userDataAccessObject.get(inputData.getUsername());
        if (user == null) {
            presenter.prepareFailView("Could not find your account. Please log in again.");
            return;
        }

        final Passport passport = passportDataAccessObject.getPassport(user.getUserId());
        final String dishName = dishNameOf(passport, inputData.getStampId());
        if (dishName == null || !passport.removeStamp(inputData.getStampId())) {
            presenter.prepareFailView("That stamp no longer exists.");
            return;
        }

        passportDataAccessObject.savePassport(passport);
        presenter.prepareSuccessView(new DeleteStampOutputData(user.getUserName(), dishName));
    }

    /** The dish name of the stamp with this ID, or null if the passport has no such stamp. */
    private static String dishNameOf(Passport passport, String stampId) {
        for (DishStamp stamp : passport.getStamps()) {
            if (stamp.getId().equals(stampId)) {
                return stamp.getDish().getName();
            }
        }
        return null;
    }
}
