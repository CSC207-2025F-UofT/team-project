package use_case.saved_queries;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Contains the saved observations and the index of the selected observation.
 */
public class SavedQueriesOutputData {
    private final List<ObservationData> results;
    private final int selectedIndex;

    /**
     * Creates a SavedQueriesOutputData with the given results and index.
     * @param results The list of saved observations.
     * @param selectedIndex The selected index, or -1 if nothing is selected.
     */
    public SavedQueriesOutputData(List<ObservationData> results,
                                  int selectedIndex) {
        this.results = Collections.unmodifiableList(
                new ArrayList<>(results));
        this.selectedIndex = selectedIndex;
    }

    /**
     * Gets the saved observations.
     * @return An unmodifiable list of saved observations.
     */
    public List<ObservationData> getResults() {
        return results;
    }

    /**
     * Gets the index of the selected observation.
     * @return The selected index, or -1 if nothing is selected.
     */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /**
     * Contains the values of one observation needed by the presenter.
     */
    public static class ObservationData {
        private final String name;
        private final int time;
        private final float longitude;
        private final float latitude;
        private final float azimuth;
        private final float altitude;

        /**
         * Creates an ObservationData with the given observation values.
         * @param name The name of the observed object.
         * @param time The observation time as a UNIX timestamp.
         * @param longitude The longitude of the observation point.
         * @param latitude The latitude of the observation point.
         * @param azimuth The azimuth of the observed object.
         * @param altitude The altitude of the observed object.
         */
        public ObservationData(String name, int time, float longitude,
                               float latitude, float azimuth, float altitude) {
            this.name = name;
            this.time = time;
            this.longitude = longitude;
            this.latitude = latitude;
            this.azimuth = azimuth;
            this.altitude = altitude;
        }

        /** @return The name of the observed object. */
        public String getName() { return name; }

        /** @return The observation time as a UNIX timestamp. */
        public int getTime() { return time; }

        /** @return The longitude of the observation point. */
        public float getLongitude() { return longitude; }

        /** @return The latitude of the observation point. */
        public float getLatitude() { return latitude; }

        /** @return The azimuth of the observed object. */
        public float getAzimuth() { return azimuth; }

        /** @return The altitude of the observed object. */
        public float getAltitude() { return altitude; }
    }
}
