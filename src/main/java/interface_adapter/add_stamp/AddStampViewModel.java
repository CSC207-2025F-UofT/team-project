package interface_adapter.add_stamp;

import java.util.ArrayList;
import java.util.List;

/**
 * The view model for the Add Stamp screen.
 */
public class AddStampViewModel {
    public static final String VIEW_NAME = "add stamp";
    public static final String TITLE_LABEL = "Add Stamp";
    public static final String SEARCH_BUTTON_LABEL = "Search";
    public static final String MANUAL_LABEL = "Enter manually";
    public static final String DISH_NAME_LABEL = "Dish name";
    public static final String DISH_NAME_LABEL = "Dish Name";
    public static final String COUNTRY_LABEL = "Country";
    public static final String DATE_LABEL = "Date (YYYY-MM-DD)";
    public static final String PLACE_LABEL = "Place";
    public static final String RATING_LABEL = "Rating";
    public static final String NOTES_LABEL = "Notes";
    public static final String RESTAURANT_LABEL = "Restaurant Name";
    public static final String SAVE_BUTTON_LABEL = "Save Stamp";
    public static final String BACK_BUTTON_LABEL = "Back";

    public static final String FIND_SECTION_LABEL = "Find your dish";
    public static final String DETAILS_SECTION_LABEL = "Stamp details";

    public static final String SEARCH_HINT = "Search for your dish, e.g. poutine";
    public static final String DISH_NAME_HINT = "e.g. Poutine";
    public static final String COUNTRY_HINT = "e.g. Canada";
    public static final String RESTAURANT_HINT = "e.g. Sid's Cafe";
    private final List<AddStampViewModelListener> listeners = new ArrayList<>();
    private AddStampState state = new AddStampState();

    /**
     * Returns the screen's current state.
     *
     * @return the screen's current state
     */
    public AddStampState getState() {
        return state;
    }

    /**
     * Replaces the screen's state. Call notifyStateChanged afterwards to redraw the view.
     *
     * @param state the new state
     */
    public void setState(AddStampState state) {
        this.state = state;
    }

    /**
     * Registers a listener to be told when the state changes.
     *
     * @param listener the listener, usually the view
     */
    public void addListener(AddStampViewModelListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the state has changed.
     */
    public void notifyStateChanged() {
        for (AddStampViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
    /**
     * Formats the passport summary line shown under the form.
     *
     * @param stamps how many stamps the passport has
     * @param countries how many different countries they cover
     * @return text like "Passport: 3 stamps · 2 countries"
     */
    public static String passportSummary(int stamps, int countries) {
        String stampWord = stamps == 1 ? "stamp" : "stamps";
        String countryWord = countries == 1 ? "country" : "countries";
        return "Passport: " + stamps + " " + stampWord + " · " + countries + " " + countryWord;
    }
}