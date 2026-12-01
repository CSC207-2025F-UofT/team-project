package interface_adapter.profile_creation;

import java.util.ArrayList;
import java.util.List;

public class ProfileCreationViewModel {

    /**
     * The ViewModel for the Profile Creation View.
     */
        private final List<ProfileCreationViewModelListener> listeners = new ArrayList<>();

        public static final String VIEW_NAME = "profile creation";

        private ProfileCreationState state = new ProfileCreationState();

        public ProfileCreationState getState() {
            return this.state;
        }

        public void setState(ProfileCreationState state) {
            this.state = state;
        }

        public void addListener(ProfileCreationViewModelListener listener) {
            listeners.add(listener);
        }

        public String getViewName() {return VIEW_NAME;}

        public void notifyStateChanged() {
            for (ProfileCreationViewModelListener listener : listeners) {
                listener.stateChanged();
            }
        }
    }
