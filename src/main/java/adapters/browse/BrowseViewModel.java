package adapters.browse;

import adapters.ViewModel;

public final class BrowseViewModel extends ViewModel<BrowseState> {
    public BrowseViewModel() {
        super("browse", new BrowseState());
    }
}
