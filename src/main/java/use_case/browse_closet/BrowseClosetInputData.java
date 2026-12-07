package use_case.browse_closet;

/**
 * The input data for the browse closet use case.
 */

public class BrowseClosetInputData {
  private final BrowseClosetFilter filter;
  /**
   * Constructs a BrowseClosetInputData.
   *
   * @param filter the filter criteria used to browse the closet
   */

  public BrowseClosetInputData(BrowseClosetFilter filter) {
    this.filter = filter;
  }
  /**
   * Constructs a BrowseClosetInputData.
   *
   * @return the filter used to browse the closet
   */

  public BrowseClosetFilter getFilter() {
    return filter;
  }
}
