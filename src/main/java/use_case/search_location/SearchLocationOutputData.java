package use_case.search_location;

/**
 * The place that was found, as reported back to the presenter.
 */
public class SearchLocationOutputData {
    private final String name;
    private final double latitude;
    private final double longitude;
    private final byte[] mapImage;

    /**
     * Creates the output data.
     * @param name the place's full name
     * @param latitude the place's latitude
     * @param longitude the place's longitude
     * @param mapImage a map of the place (PNG bytes), or null if the map could not be drawn
     */
    public SearchLocationOutputData(String name, double latitude, double longitude, byte[] mapImage) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.mapImage = mapImage == null ? null : mapImage.clone();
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

    /**
     * Returns the map image.
     * @return PNG bytes, or null if the map could not be drawn
     */
    public byte[] getMapImage() {
        return mapImage == null ? null : mapImage.clone();
    }
}
