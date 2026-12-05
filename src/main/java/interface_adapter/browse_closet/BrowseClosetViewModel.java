package interface_adapter.browse_closet;
// view model holds that state and provides methods to notify the screen when it changes

import interface_adapter.ViewModel;
import interface_adapter.ViewNames;

public class BrowseClosetViewModel extends ViewModel<BrowseClosetState> {

    public BrowseClosetViewModel() {
        super(ViewNames.CLOSET);
        setState(new BrowseClosetState());
    }
}