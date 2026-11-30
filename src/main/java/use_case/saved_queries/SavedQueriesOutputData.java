package use_case.saved_queries;

import entity.EphemerisData;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Contains the saved observations and the index of the selected observation.
 */
public class SavedQueriesOutputData {
    private final List<EphemerisData> results;
    private final int selectedIndex;

    /**
     * Creates a SavedQueriesOutputData with the given results and index.
     * @param results The list of saved observations.
     * @param selectedIndex The selected index, or -1 if nothing is selected.
     */
    public SavedQueriesOutputData(List<EphemerisData> results,
                                  int selectedIndex) {
        this.results = Collections.unmodifiableList(
                new ArrayList<>(results));
        this.selectedIndex = selectedIndex;
    }

    /**
     * Gets the saved observations.
     * @return An unmodifiable list of saved observations.
     */
    public List<EphemerisData> getResults() {
        return results;
    }

    /**
     * Gets the index of the selected observation.
     * @return The selected index, or -1 if nothing is selected.
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }
}