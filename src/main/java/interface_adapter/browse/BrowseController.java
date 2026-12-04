package interface_adapter.browse;

import use_case.browse.BrowseInputBoundary;

public class BrowseController {

    private final BrowseInputBoundary interactor;

    public BrowseController(
            BrowseInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void refresh() {
        interactor.refresh();
    }
}
