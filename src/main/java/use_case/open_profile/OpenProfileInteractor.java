package use_case.open_profile;

import entities.Passport;
import entities.User;

/**
 * The Open Profile Interactor. Works out the stats shown on the Profile screen from the user's
 * passport.
 */
public class OpenProfileInteractor implements OpenProfileInputBoundary {

    private final OpenProfileUserDataAccessInterface userDataAccessObject;
    private final OpenProfileDataAccessInterface passportDataAccessObject;
    private final OpenProfileCountryDataAccessInterface countryDataAccessObject;
    private final OpenProfileOutputBoundary presenter;

    /**
     * Creates the Open Profile interactor.
     *
     * @param userDataAccessObject looks up the user's account
     * @param passportDataAccessObject loads the user's passport
     * @param countryDataAccessObject gives each country's name and region
     * @param presenter shows the profile stats
     */
    public OpenProfileInteractor(
            OpenProfileUserDataAccessInterface userDataAccessObject,
            OpenProfileDataAccessInterface passportDataAccessObject,
            OpenProfileCountryDataAccessInterface countryDataAccessObject,
            OpenProfileOutputBoundary presenter) {
        this.userDataAccessObject = userDataAccessObject;
        this.passportDataAccessObject = passportDataAccessObject;
        this.countryDataAccessObject = countryDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(OpenProfileInputData inputData) {
        final User user = userDataAccessObject.get(inputData.getUsername());
        if (user == null) {
            presenter.prepareFailView("Could not find your account. Please log in again.");
            return;
        }

        final Passport passport = passportDataAccessObject.getPassport(user.getUserId());
        final ComputedStats stats =
                ProfileStats.compute(
                        user.getUserName(),
                        passport,
                        countryDataAccessObject.getCountryNamesByCode(),
                        countryDataAccessObject.getRegionByCode());
        presenter.prepareSuccessView(new OpenProfileOutputData(stats));
    }
}
