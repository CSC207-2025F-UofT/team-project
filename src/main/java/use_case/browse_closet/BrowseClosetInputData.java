package use_case.browse_closet;

/**
 * TODO: RIE
 */
public class BrowseClosetInputData {
    private final BrowseClosetFilter filter;
    public BrowseClosetInputData(BrowseClosetFilter filter) {
        this.filter = filter;
    }

    public BrowseClosetFilter getFilter() {
        return filter;
    }
}