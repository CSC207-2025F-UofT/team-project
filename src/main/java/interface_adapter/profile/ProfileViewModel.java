package interface_adapter.profile;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

public class ProfileViewModel extends ViewModel <ProfileState> {

    public ProfileViewModel(){
        super(ViewNames.PROFILE);
        setState(new ProfileState());
    }

}
