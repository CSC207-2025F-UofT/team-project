package use_case.get_ephemeris;

/**
 * Input Boundary for actions which are related to finding the ephemeris data of a celestial object.
 */
public interface GetEphemerisInputBoundary {

    /**
     * Finds the ephemeris data for a celestial object.
     * @param inputData the object, location, and time range to search
     */
    void execute(GetEphemerisInputData inputData);
}
