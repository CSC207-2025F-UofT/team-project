package interface_adapter.browse;

import interface_adapter.ViewModel;

public class BrowseViewModel
        extends ViewModel<BrowseState> {

    public static final String VIEW_NAME = "browse";

    public BrowseViewModel() {
        super(VIEW_NAME);
        setState(new BrowseState());
    }
}
