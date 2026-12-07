package use_case.look_up_place_name;

// The Input Data for the Look Up Place Name Use Case: the position to name.
public class LookUpPlaceNameInputData {

    private final double latitude;
    private final double longitude;

    public LookUpPlaceNameInputData(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    double getLatitude() {
        return latitude;
    }

    double getLongitude() {
        return longitude;
    }
}
