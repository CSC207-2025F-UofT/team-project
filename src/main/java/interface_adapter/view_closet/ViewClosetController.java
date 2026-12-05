package interface_adapter.view_closet;

import use_case.view_closet.BrowseClosetInputBoundary;
import use_case.view_closet.BrowseClosetInputData;
import use_case.view_closet.BrowseClosetFilter;

public class ViewClosetController {
    private final BrowseClosetInputBoundary interactor;
    public static final String ALL = "ALL";
    public static final String TOPS = "TOPS";
    public static final String BOTTOMS = "BOTTOMS";

    public ViewClosetController(BrowseClosetInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String filter) {
        interactor.execute(new BrowseClosetInputData(BrowseClosetFilter.valueOf(filter)));
    }
}