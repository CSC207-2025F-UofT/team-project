package api;

/**
 * Defines the methods that a HorizonsCall class must implement to make calls to NASA's Horizons API.
 */
public interface HorizonsCallBoundary extends APICallBoundary {

    /**
     * Adds a command header to the API call.
     * @param command The command to be added.
     * @return The body text of the returned call.
     */
    public String getBodySearch(String command);

    /**
     * Adds headers necessary for getting ephemeris data.
     * @param command The command for the searched body.
     * @param startTime The start time of the search.
     * @param endTime The end time of the search.
     * @param longitude The longitude of the observation point.
     * @param latitude The latitude of the observation point.
     * @return The body text of the returned call.
     */
    public String getEphemerisData(String command, String startTime, String endTime, String longitude, String latitude);
}
