package interface_adapter.get_ephemeris;

import entity.EphemerisData;

import java.util.ArrayList;
import java.util.List;

/**
 * The state for the Get Ephemeris View Model.
 */
public class GetEphemerisState {

    private List<EphemerisData> ephemerisData = new ArrayList<>();
    private String ephemerisError;

    public List<EphemerisData> getEphemerisData() {
        return new ArrayList<>(ephemerisData);
    }

    public void setEphemerisData(List<EphemerisData> ephemerisData) {
        this.ephemerisData = new ArrayList<>(ephemerisData);
    }

    public String getEphemerisError() {
        return ephemerisError;
    }

    public void setEphemerisError(String ephemerisError) {
        this.ephemerisError = ephemerisError;
    }
}

