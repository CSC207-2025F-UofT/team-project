package interface_adapter.body_code_search;

/** Presentation state for the search dialog's active card and visibility. */
public class SearchState {

    /** The available search cards inside the dialog. */
    public enum SearchModes { MAJOR_BODY, SMALL_BODY };

    private SearchModes searchMode;
    private boolean isDisplayed;

    /** Creates the default hidden dialog state with major-body mode selected. */
    public SearchState() {
        this(SearchModes.MAJOR_BODY, false);
    }

    /** Creates a visible state with the supplied search card active. */
    public SearchState(SearchModes searchMode) {
        this(searchMode, true);
    }

    /** Creates a state with an explicit active card and visibility. */
    public SearchState(SearchModes searchMode, boolean isDisplayed) {
        this.searchMode = searchMode;
        this.isDisplayed = isDisplayed;
    }

    /** Selects the active search card. */
    public void setSearchMode(SearchModes searchMode) { this.searchMode = searchMode; }

    /** Returns the active search card. */
    public SearchModes getSearchMode() { return this.searchMode; }

    /** Sets whether the search dialog is displayed. */
    public void setIsDisplayed(boolean displayState) { this.isDisplayed = displayState; }

    /** Returns whether the search dialog is displayed. */
    public boolean getIsDisplayed() { return this.isDisplayed; }
}
