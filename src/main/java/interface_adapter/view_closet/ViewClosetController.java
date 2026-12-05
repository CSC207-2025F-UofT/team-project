package interface_adapter.view_closet;

import use_case.view_closet.ViewClosetInputBoundary;
import use_case.view_closet.ViewClosetInputData;
import use_case.view_closet.ViewClosetFilter;

public class ViewClosetController {
    private final ViewClosetInputBoundary interactor;
    public static final String ALL = "ALL";
    public static final String TOPS = "TOPS";
    public static final String BOTTOMS = "BOTTOMS";

    public ViewClosetController(ViewClosetInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String filter) {
        interactor.execute(new ViewClosetInputData(ViewClosetFilter.valueOf(filter)));
    }
}