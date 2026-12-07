package interface_adapter.browse_closet;

import use_case.browse_closet.BrowseClosetFilter;
import use_case.browse_closet.BrowseClosetInputBoundary;
import use_case.browse_closet.BrowseClosetInputData;

/**
 * The controller for the browse closet use case.
 */

public class BrowseClosetController {
  private final BrowseClosetInputBoundary interactor;
  public static final String ALL = "ALL";
  public static final String TOPS = "TOPS";
  public static final String BOTTOMS = "BOTTOMS";

  public BrowseClosetController(BrowseClosetInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String filter) {
    interactor.execute(new BrowseClosetInputData(BrowseClosetFilter.valueOf(filter)));
  }
}
