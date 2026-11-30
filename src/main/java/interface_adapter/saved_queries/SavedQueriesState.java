package interface_adapter.saved_queries;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Represents the information displayed in the saved queries view.
 */
public class SavedQueriesState {
    private final List<String> summaries;
    private final int selectedIndex;
    private final String details;
    private final String message;

    /**
     * Creates a SavedQueriesState with the given display information.
     * @param summaries The summaries of the saved observations.
     * @param selectedIndex The selected index, or -1 if nothing is selected.
     * @param details The details of the selected observation.
     * @param message The message displayed to the user.
     */
    public SavedQueriesState(List<String> summaries,
                             int selectedIndex,
                             String details,
                             String message) {
        this.summaries = Collections.unmodifiableList(
                new ArrayList<>(summaries));
        this.selectedIndex = selectedIndex;
        this.details = details;
        this.message = message;
    }

    /**
     * Gets the summaries of the saved observations.
     * @return The list of observation summaries.
     */
    public List<String> getSummaries() {
        return summaries;
    }

    /**
     * Gets the index of the selected observation.
     * @return The selected index, or -1 if nothing is selected.
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /**
     * Gets the details of the selected observation.
     * @return The details displayed in the view.
     */
    public String getDetails() {
        return details;
    }

    /**
     * Gets the message displayed to the user.
     * @return The current display message.
     */
    public String getMessage() {
        return message;
    }
}