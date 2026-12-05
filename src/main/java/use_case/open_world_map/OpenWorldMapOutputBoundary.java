package use_case.open_world_map;

import java.util.Map;

/** Output boundary for the Open World Map use case. */
public interface OpenWorldMapOutputBoundary {
    /**
     * Shows the map.
     *
     * @param countries each tried country's stamp summary, by ISO code
     */
    void openMap(Map<String, CountryStampSummary> countries);

    /** Sends the user to log in because nobody is signed in. */
    void requireLogin();
}
