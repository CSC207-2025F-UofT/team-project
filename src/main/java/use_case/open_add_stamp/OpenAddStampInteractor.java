package use_case.open_add_stamp;

import entities.Passport;
import entities.User;
import use_case.stamp_dish.CountryListDataAccessInterface;

/**
 * Interactor for opening the Add Stamp screen: finds the logged-in user and loads their passport
 * totals.
 */
public class OpenAddStampInteractor implements OpenAddStampInputBoundary {
    private final OpenAddStampUserDataAccessInterface userDataAccess;
    private final OpenAddStampPassportDataAccessInterface passportDataAccess;
    private final CountryListDataAccessInterface countryList;
    private final OpenAddStampOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param userDataAccess finds the logged-in user
     * @param passportDataAccess loads passports
     * @param countryList the list of valid countries
     * @param presenter receives the result
     */
    public OpenAddStampInteractor(
            OpenAddStampUserDataAccessInterface userDataAccess,
            OpenAddStampPassportDataAccessInterface passportDataAccess,
            CountryListDataAccessInterface countryList,
            OpenAddStampOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.passportDataAccess = passportDataAccess;
        this.countryList = countryList;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = userDataAccess.getCurrentUsername();
        User user;
        if (username == null) {
            user = null;
        } else {
            user = userDataAccess.get(username);
        }
        if (user == null) {
            presenter.prepareNotLoggedInView();
            return;
        }
        Passport passport = passportDataAccess.getPassport(user.getUserId());
        OpenAddStampOutputData outputdata =
                new OpenAddStampOutputData(
                        user.getUserId(),
                        countryList.getCountryNamesByCode(),
                        passport.getStamps().size(),
                        passport.countriesTried().size());
        presenter.prepareSuccessView(outputdata);
    }
}
