package api;

/**
 * Defines the methods that a HorizonsCall class must implement to make calls to NASA's Horizons API.
 */
public interface HorizonsCallBoundary extends APICallBoundary {

    /**
     * Adds a command header to the API call.
     * @param command The command to be added.
     */
    public void addCommandHeader(String command);

    /**
     * Adds headers necessary for getting ephemeris data.
     * @param startTime The start time of the search.
     * @param endTime The end time of the search.
     * @param longitude The longitude of the observation point.
     * @param latitude The latitude of the observation point.
     */
    public void addEphemerisHeaders(String startTime, String endTime, String longitude, String latitude);
}
