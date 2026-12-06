package interface_adapter.get_ephemeris;

import use_case.get_ephemeris.GetEphemerisInputBoundary;
import use_case.get_ephemeris.GetEphemerisInputData;

import java.time.Instant;

/**
 * Controller for the Ephemeris Data Use Case.
 */
public class GetEphemerisController {

    private final GetEphemerisInputBoundary ephemerisInteractor;

    public GetEphemerisController(GetEphemerisInputBoundary ephemerisInteractor) {
        this.ephemerisInteractor = ephemerisInteractor;
    }

    /**
     * Executes the Get Ephemeris Use Case.
     * @param objectName the name or ID of the celestial object
     * @param longitude the observer's longitude
     * @param latitude the observer's latitude
     * @param startTime the beginning of the observation period
     * @param endTime the end of the observation period
     */
    public void execute(String objectName, double longitude, double latitude, Instant startTime, Instant endTime) {
        final GetEphemerisInputData ephemerisInputData = new GetEphemerisInputData(objectName, longitude, latitude,
                startTime, endTime);

        ephemerisInteractor.execute(ephemerisInputData);
    }
}
