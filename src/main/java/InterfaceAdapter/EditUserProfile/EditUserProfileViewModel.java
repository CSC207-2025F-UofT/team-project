package InterfaceAdapter.EditUserProfile;

import InterfaceAdapter.SignUp.SignUpState;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.ViewModelListener;
import InterfaceAdapter.State;

import java.util.ArrayList;
import java.util.List;

public class EditUserProfileViewModel implements ViewModel {
    public static final String VIEW_NAME = "edit profile";
    public static final String PROFILE_VIEW_NAME = "view updated profile";


    private final List<ViewModelListener> listeners = new ArrayList<>();
    private EditUserProfileState state = new EditUserProfileState();

    public EditUserProfileState getState() {
        return state;
    }

    @Override
    public void setState(State state) {
        if (!(state instanceof EditUserProfileState)) {
            throw new IllegalArgumentException("EditUserProfileViewModel requires EditUserProfileState.");
        }
        this.state = (EditUserProfileState) state;
    }

    @Override
    public void addListener(ViewModelListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyStateChanged() {
        for (ViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
