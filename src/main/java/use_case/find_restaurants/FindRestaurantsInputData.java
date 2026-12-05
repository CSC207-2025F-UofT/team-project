package use_case.find_restaurants;

public class FindRestaurantsInputData {
    private final String isoCode;
    private final String address;
    private final double radiusKm;
    private final boolean useCurrentLocation;

    public FindRestaurantsInputData(String isoCode, String address, double radiusKm) {
        this(isoCode, address, radiusKm, false);
    }

    public FindRestaurantsInputData(
            String isoCode, String address, double radiusKm, boolean useCurrentLocation) {
        this.isoCode = isoCode;
        this.address = address;
        this.radiusKm = radiusKm;
        this.useCurrentLocation = useCurrentLocation;
    }

    public static FindRestaurantsInputData forCurrentLocation(String isoCode, double radiusKm) {
        return new FindRestaurantsInputData(isoCode, "", radiusKm, true);
    }

    public String isoCode() {
        return isoCode;
    }

    public String address() {
        return address;
    }

    public double radiusKm() {
        return radiusKm;
    }

    public boolean useCurrentLocation() {
        return useCurrentLocation;
    }
}
