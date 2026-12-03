package data_access;

import entity.EphemerisData;
import entity.ObserverLocation;
import use_case.get_ephemeris.CelestialPositionDataAccessInterface;

import java.time.Instant;
import java.util.List;

public class HorizonsEphemerisDataAccessObject implements CelestialPositionDataAccessInterface {


    @Override
    public List<EphemerisData> getEphemeris(String objectName, ObserverLocation location, Instant startTime, Instant endTime) {
        return List.of();
    }
}
