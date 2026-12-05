/** The View Model for DiscoverDishesView. */
package interface_adapter.discover_dishes;

import java.util.ArrayList;
import java.util.List;

/** Holds the current search state and distributes discovery events to registered listeners. */
public class DiscoverDishesViewModel {
    public static final String TITLE_LABEL = "Discover Dishes";
    public static final String BACK_LABEL = "Back";
    public static final String PREV_PAGE_LABEL = "Prev";
    public static final String NEXT_PAGE_LABEL = "Next";
    public static final String BUCKET_LIST_LABEL = "View My Bucket List";
    public static final String NEARBY_RESTAURANT_LABEL = "Find Restaurants Nearby";
    public static final String COUNTRY_LABEL = "Pick a Country";
    public static final String COUNTRY_FIELD_LABEL = "Country";
    public static final String SEARCH_BUTTON_LABEL = "Search";
    public static final String DISH_INPUT_LABEL = "Dish";
    public static final String DISH_HINT = "e.g. Tacos";
    public static final String APPLY_LABEL = "Apply";

    public static final String VIEW_NAME = "Discover Dishes";

    private final List<DiscoverDishesViewModelListener> listeners = new ArrayList<>();

    private DiscoverDishesState state = new DiscoverDishesState();

    /**
     * Supplies the search and display state shared with the Discover view.
     *
     * @return the current Discover state
     */
    public DiscoverDishesState getState() {
        return this.state;
    }

    /**
     * Replaces the search and display state shared with the Discover view.
     *
     * @param state replacement Discover state
     */
    public void setState(DiscoverDishesState state) {
        this.state = state;
    }

    /**
     * Registers a recipient of Discover events.
     *
     * @param listener recipient of discovery events
     */
    public void addListener(DiscoverDishesViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Associates the Discover screen with the owner of the active bucket list.
     *
     * @param userId stable ID of the passport owner
     */
    public void openForUser(String userId) {
        for (DiscoverDishesViewModelListener listener : listeners) {
            listener.openForUser(userId);
        }
    }

    /**
     * Delivers a matching recipe for the indicated result slot.
     *
     * @param dish recipe associated with this operation
     * @param dishIndex zero-based card position within the results page
     */
    public void notifyStateChanged(DishCardData dish, int dishIndex) {
        for (DiscoverDishesViewModelListener listener : listeners) {
            listener.stateChanged(dish, dishIndex);
        }
    }

    /**
     * Reports that the search returned no matching dishes.
     *
     * @param info feedback text from the search use case
     */
    public void notifyStateChanged(String info) {
        for (DiscoverDishesViewModelListener listener : listeners) {
            listener.stateChanged(info);
        }
    }

    /**
     * Reports the available page count after an out-of-range request.
     *
     * @param info feedback text from the search use case
     * @param pages total number of available results pages
     */
    public void notifyStateChanged(String info, int pages) {
        for (DiscoverDishesViewModelListener listener : listeners) {
            listener.stateChanged(info, pages);
        }
    }

    /**
     * Notifies listeners of an error to display.
     *
     * @param message message describing the failure
     */
    public void notifyError(String message) {
        for (DiscoverDishesViewModelListener listener : listeners) {
            listener.showError(message);
        }
    }
}
