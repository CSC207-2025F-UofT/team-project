package use_case.look_up_place_name;

// The Output Data for the Look Up Place Name Use Case: a position and the name found for it.
public class LookUpPlaceNameOutputData {

    private final double latitude;
    private final double longitude;
    private final String placeName;

    public LookUpPlaceNameOutputData(double latitude, double longitude, String placeName) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.placeName = placeName;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getPlaceName() {
        return placeName;
    }
}
