package interface_adapter.profile;

import use_case.profile.ProfileInputBoundary;
import use_case.profile.ProfileInputData;

public class ProfileController {

    private final ProfileInputBoundary interactor;

    public ProfileController(ProfileInputBoundary interactor){
        this.interactor = interactor;
    }

    public void loadProfile(){
        interactor.loadProfile();
    }

    public void execute(String name, String zipCode, String countryCode){
        ProfileInputData inputData = new ProfileInputData(name, zipCode, countryCode);

        interactor.execute(inputData);
    }

    public void logout(){
        interactor.logout();
    }

}
