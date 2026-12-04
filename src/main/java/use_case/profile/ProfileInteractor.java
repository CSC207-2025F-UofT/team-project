package use_case.profile;

import entity.user.User;
import entity.user.UserSession;

import java.util.Locale;


public class ProfileInteractor implements ProfileInputBoundary {

    private final ProfileAccessInterface userDatabase;
    private final ProfileOutputBoundary presenter;
    private final UserSession userSession;

    public ProfileInteractor( ProfileAccessInterface userDatabase, ProfileOutputBoundary presenter, UserSession userSession){
        this.userDatabase = userDatabase;
        this.presenter = presenter;
        this.userSession = userSession;

    }

    @Override
    public void loadProfile(){
        if (!userSession.isLoggedIn()){
            presenter.prepareFailView("Please log in first.");
            return;
        }

        User user = userDatabase.getUser(userSession.getCurrentUsername());

        if (user == null){
            presenter.prepareFailView("User not found.");
            return;
        }
        presenter.prepareProfileView(createOutputData(user));
    }

    @Override
    public void execute(ProfileInputData inputData){
        if (!userSession.isLoggedIn()){
            presenter.prepareFailView("Please log in first.");
            return;
        }

        String name = inputData.getName();
        String zipCode = inputData.getZipCode();
        String countryCode = inputData.getCountryCode();

        if (name == null|| name.isBlank() || zipCode == null || zipCode.isBlank() || countryCode == null || countryCode.isBlank()){
            presenter.prepareFailView("Please complete all required fields.");

            return;
        }

        if (!countryCode.strip().matches("[a-zA-Z]{2}")){
            presenter.prepareFailView("Invalid country code.");
            return;
        }

        User currentUser = userDatabase.getUser(userSession.getCurrentUsername());

        if (currentUser == null){
            presenter.prepareFailView("User not found.");
            return;
        }

        User updateUser = new User(currentUser.getId(), currentUser.getUsername(), currentUser.getPasswordH(), name.strip(), zipCode.strip().toUpperCase(Locale.ROOT), countryCode.strip().toUpperCase(Locale.ROOT) );

        try { userDatabase.save(updateUser);
        } catch(IllegalStateException e){
            presenter.prepareFailView("Unable to save profile changes.");
            return;
        }

        presenter.prepareSuccessView(createOutputData(updateUser));
    }

    @Override
    public void logout(){
        userSession.logout();
        presenter.prepareLogoutView();
    }

    private ProfileOutputData createOutputData(User user){
        return new ProfileOutputData(user.getUsername(), user.getName(), user.getZipCode(), user.getCountryCode());
    }


}
