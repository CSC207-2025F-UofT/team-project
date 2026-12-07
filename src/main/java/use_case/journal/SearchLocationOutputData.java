package use_case.journal;

public class SearchLocationOutputData {

    private final String name;
    private final double latitude;
    private final double longitude;

    // PNG bytes, or null if the map could not be drawn.
    private final byte[] mapImage;

    public SearchLocationOutputData(
            String name,
            double latitude,
            double longitude,
            byte[] mapImage) {

        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mapImage = mapImage;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public byte[] getMapImage() {
        return mapImage;
    }
}
