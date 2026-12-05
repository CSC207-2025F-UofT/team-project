package use_case.view_profile;

import entities.Passport;
import entities.User;

/**
 * The View Profile Interactor. Works out the stats shown on the Profile screen from the user's
 * passport.
 */
public class ViewProfileInteractor implements ViewProfileInputBoundary {

    private final ViewProfileUserDataAccessInterface userDataAccessObject;
    private final ViewProfileDataAccessInterface passportDataAccessObject;
    private final ViewProfileCountryDataAccessInterface countryDataAccessObject;
    private final ViewProfileOutputBoundary presenter;

    /**
     * Creates the View Profile interactor.
     *
     * @param userDataAccessObject looks up the user's account
     * @param passportDataAccessObject loads the user's passport
     * @param countryDataAccessObject gives each country's name and region
     * @param presenter shows the profile stats
     */
    public ViewProfileInteractor(
            ViewProfileUserDataAccessInterface userDataAccessObject,
            ViewProfileDataAccessInterface passportDataAccessObject,
            ViewProfileCountryDataAccessInterface countryDataAccessObject,
            ViewProfileOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.countryDataAccessObject = countryDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewProfileInputData inputData) {
        final User user = userDataAccessObject.get(inputData.getUsername());
        if (user == null) {
            presenter.prepareFailView("Could not find your account. Please log in again.");
            return;
        }

        final Passport passport = passportDataAccessObject.getPassport(user.getUserId());
        presenter.prepareSuccessView(
                ProfileStats.compute(
                        user.getUserName(),
                        passport,
                        countryDataAccessObject.getCountryNamesByCode(),
                        countryDataAccessObject.getRegionByCode()));
    }
}
