package adapters.browse;

import adapters.ViewModel;

/** View model for the browse page. */
public final class BrowseViewModel extends ViewModel<BrowseState> {
    public BrowseViewModel() {
        super("browse", new BrowseState());
    }
}
