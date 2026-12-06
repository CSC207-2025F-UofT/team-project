package use_case.get_ephemeris;

import entity.EphemerisData;

import java.util.ArrayList;
import java.util.List;

/**
 * Output Data for the Get Ephemeris Data Use Case.
 */
public class GetEphemerisOutputData {

    private final List<EphemerisData> ephemerisData;

    public GetEphemerisOutputData(List<EphemerisData> ephemerisData) {
        this.ephemerisData = new ArrayList<>(ephemerisData);
    }

    public List<EphemerisData> getEphemerisData() {
        return new ArrayList<>(ephemerisData);
    }
}
