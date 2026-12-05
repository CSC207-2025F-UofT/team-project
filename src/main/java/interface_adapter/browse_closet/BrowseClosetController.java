package interface_adapter.browse_closet;

import use_case.browse_closet.BrowseClosetBoundary;
import use_case.browse_closet.BrowseClosetInputData;
import use_case.browse_closet.BrowseClosetFilter;

public class BrowseClosetController {
    private final BrowseClosetBoundary interactor;

    public BrowseClosetController(BrowseClosetBoundary interactor) {
        this.interactor = interactor;
    }
    public void execute(BrowseClosetFilter filter) {
        interactor.execute(new BrowseClosetInputData(filter));
    }
}
