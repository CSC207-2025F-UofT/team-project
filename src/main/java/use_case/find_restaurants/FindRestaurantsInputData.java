package use_case.find_restaurants;

/** The input for the Find Restaurants use case. */
public class FindRestaurantsInputData {
    private final String isoCode;
    private final String address;
    private final double radiusKm;
    private final boolean useCurrentLocation;

    /**
     * Creates input for a search near a typed address.
     *
     * @param isoCode the ISO code of the country whose food to look for
     * @param address the address to search near
     * @param radiusKm how far to search, in km
     */
    public FindRestaurantsInputData(String isoCode, String address, double radiusKm) {
        this(isoCode, address, radiusKm, false);
    }

    /**
     * Creates the input.
     *
     * @param isoCode the ISO code of the country whose food to look for
     * @param address the address to search near (ignored when using the current location)
     * @param radiusKm how far to search, in km
     * @param useCurrentLocation whether to search near the user's approximate location instead
     */
    public FindRestaurantsInputData(
            String isoCode, String address, double radiusKm, boolean useCurrentLocation) {
        this.isoCode = isoCode;
        this.address = address;
        this.radiusKm = radiusKm;
        this.useCurrentLocation = useCurrentLocation;
    }

    /**
     * Creates input for a search near the user's approximate current location.
     *
     * @param isoCode the ISO code of the country whose food to look for
     * @param radiusKm how far to search, in km
     * @return the input
     */
    public static FindRestaurantsInputData forCurrentLocation(String isoCode, double radiusKm) {
        return new FindRestaurantsInputData(isoCode, "", radiusKm, true);
    }

    /**
     * Returns the country to search for.
     *
     * @return the country's ISO code
     */
    public String isoCode() {
        return isoCode;
    }

    /**
     * Returns the address to search near.
     *
     * @return the address
     */
    public String address() {
        return address;
    }

    /**
     * Returns how far to search.
     *
     * @return the radius in km
     */
    public double radiusKm() {
        return radiusKm;
    }

    /**
     * Returns whether to search near the user's current location.
     *
     * @return true to use the current location instead of the address
     */
    public boolean useCurrentLocation() {
        return useCurrentLocation;
    }
}
