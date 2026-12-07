package adapters.viewProduct;

import adapters.ViewModel;

/** Holds the state of the product page. */
public final class ViewProductViewModel extends ViewModel<ViewProductState> {
    public static final String VIEW_NAME = "viewProduct";
    public static final String CLOSE_TOOLTIP = "Close";
    public static final String BOOKMARK_TOOLTIP = "Add to a collection";
    public static final String BOOKMARK_SAVED_TOOLTIP = "Saved. Change collections";
    public static final String LOADING_TEXT = "Loading...";
    public static final String NO_PRICE_TEXT = "Price unavailable";
    public static final String UNTITLED_TEXT = "Untitled item";

    public ViewProductViewModel() {
        super(VIEW_NAME, ViewProductState.empty());
    }
}
