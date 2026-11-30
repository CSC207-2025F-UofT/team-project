package use_case.get_ephemeris;

import entity.ObserverLocation;
import java.time.Instant;

/**
 * The Input Data for the Best Viewing Times Use Case.
 */
public class GetEphemerisInputData {

    private final String objectName;
    private final ObserverLocation location;
    private final Instant startTime;
    private final Instant endTime;

    public GetEphemerisInputData(String objectName, double longitude, double latitude, Instant startTime,
                                 Instant endTime) {
        this.objectName = objectName;
        this.location = new ObserverLocation(latitude, longitude);
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getObjectName() {
        return objectName;
    }

    public ObserverLocation getLocation() {
        return location;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }
}
