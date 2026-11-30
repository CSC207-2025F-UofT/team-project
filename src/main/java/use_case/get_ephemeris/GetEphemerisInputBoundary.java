package use_case.get_ephemeris;

/**
 * Input Boundary for actions which are related to finding the best viewing times of a celestial object.
 */
public interface GetEphemerisInputBoundary {

    /**
     * Finds the best viewing times for a celestial object.
     * @param inputData the object, location, and time range to search
     */
    void execute(GetEphemerisInputData inputData);
}
