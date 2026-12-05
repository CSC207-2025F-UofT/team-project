package entity;

/**
 * Represents the geographic location of a university library.
 */
public class LibraryLocation {

    private final Library library;
    private final String address;
    private final double latitude;
    private final double longitude;

    public LibraryLocation(Library library, String address,
                           double latitude, double longitude) {
        this.library = library;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Library getLibrary() {
        return library;
    }

    public String getAddress() {
        return address;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
