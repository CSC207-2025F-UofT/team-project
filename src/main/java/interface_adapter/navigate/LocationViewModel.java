package interface_adapter.navigate;

import interface_adapter.ViewModel;

/** The view model behind the location screen (card "location"). */
public class LocationViewModel extends ViewModel<LocationState> {

    public static final String VIEW_NAME = "location";

    public LocationViewModel() {
        super(VIEW_NAME);
        setState(LocationState.empty());
    }
}
