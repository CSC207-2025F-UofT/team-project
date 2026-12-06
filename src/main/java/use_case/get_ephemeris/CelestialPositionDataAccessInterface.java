package use_case.get_ephemeris;

import entity.EphemerisData;
import entity.ObserverLocation;

import java.time.Instant;
import java.util.List;


public interface CelestialPositionDataAccessInterface {

    List<EphemerisData> getEphemeris(
            String objectName,
            ObserverLocation location,
            Instant startTime,
            Instant endTime
    );
}
