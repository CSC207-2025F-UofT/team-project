package interface_adapter.welcome;

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

/**
 * screen updates when something changes
 */
public class WelcomeViewModel extends ViewModel<WelcomeState> {

    /** Starts with an empty state. */
    public WelcomeViewModel() {
        super(ViewNames.WELCOME);
        setState(new WelcomeState());
    }
}
