package use_case.find_restaurants;

import entities.Restaurant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** Interactor for the Find Restaurants use case. */
public class FindRestaurantsInteractor implements FindRestaurantsInputBoundary {
    private final CountryMappingGateway mapping;
    private final GeocodingGateway geocoder;
    private final PlacesGateway places;
    private final FindRestaurantsOutputBoundary presenter;
    private final LocationGateway locator; // null if the feature isn't wired
    private static final double MAX_RADIUS_KM = 50;

    /**
     * Creates the interactor without current-location search.
     *
     * @param mapping gives each country's cuisine tags
     * @param geocoder turns addresses into coordinates
     * @param places finds nearby restaurants
     * @param presenter shows the results
     */
    public FindRestaurantsInteractor(
            CountryMappingGateway mapping,
            GeocodingGateway geocoder,
            PlacesGateway places,
            FindRestaurantsOutputBoundary presenter) {
        this(mapping, geocoder, null, places, presenter);
    }

    /**
     * Creates the interactor.
     *
     * @param mapping gives each country's cuisine tags
     * @param geocoder turns addresses into coordinates
     * @param locator finds the user's approximate location, or null
     * @param places finds nearby restaurants
     * @param presenter shows the results
     */
    public FindRestaurantsInteractor(
            CountryMappingGateway mapping,
            GeocodingGateway geocoder,
            LocationGateway locator,
            PlacesGateway places,
            FindRestaurantsOutputBoundary presenter) {
        this.mapping = mapping;
        this.geocoder = geocoder;
        this.locator = locator;
        this.places = places;
        this.presenter = presenter;
    }

    @Override
    public void execute(FindRestaurantsInputData in) {
        if (in.useCurrentLocation()) {
            if (locator == null) {
                presenter.prepareFailView("Using your current location isn't available.");
                return;
            }
        } else if (in.address() == null || in.address().isBlank()) {
            presenter.prepareFailView("Address cannot be empty.");
            return;
        }

        double radius = in.radiusKm();
        if (Double.isNaN(radius) || Double.isInfinite(radius) || radius <= 0) {
            presenter.prepareFailView("Radius must be greater than 0.");
            return;
        }
        if (radius > MAX_RADIUS_KM) {
            presenter.prepareFailView("Radius cannot be more than " + (int) MAX_RADIUS_KM + " km.");
            return;
        }

        Set<String> countryTags = mapping.osmTagsFor(in.isoCode());
        if (countryTags.isEmpty()) {
            presenter.prepareFailView("Nearby search isn't available for this country.");
            return;
        }

        try {
            Optional<Coordinates> center =
                    in.useCurrentLocation() ? locator.locate() : geocoder.geocode(in.address());
            if (center.isEmpty()) {
                presenter.prepareFailView(
                        in.useCurrentLocation()
                                ? "Couldn't determine your location. Try typing an address instead."
                                : "Address not found.");
                return;
            }

            List<Restaurant> found = places.findNearby(center.get(), in.radiusKm(), countryTags);
            List<FindRestaurantsOutputData.RestaurantResult> results = new ArrayList<>();
            for (Restaurant r : found) {
                List<String> matching =
                        r.getCuisineTags().stream()
                                .filter(countryTags::contains)
                                .collect(Collectors.toList());
                double dist = r.distanceTo(center.get().latitude(), center.get().longitude());
                results.add(
                        new FindRestaurantsOutputData.RestaurantResult(
                                r.getName(), r.getAddress(), matching, dist));
            }
            results.sort(
                    Comparator.comparingDouble(
                            FindRestaurantsOutputData.RestaurantResult::distanceKm));

            if (results.isEmpty()) {
                presenter.prepareFailView(noResultsMessage(radius));
            } else {
                presenter.prepareSuccessView(
                        new FindRestaurantsOutputData(center.get().displayName(), results));
            }
        } catch (GatewayException e) {
            switch (e.getReason()) {
                case TIMEOUT:
                    presenter.prepareFailView("The search took too long. Please try again.");
                    break;
                case SERVER_BUSY:
                    presenter.prepareFailView(
                            "The restaurant server is busy right now. Please try again in a"
                                    + " minute.");
                    break;
                default:
                    presenter.prepareFailView(
                            "Couldn't reach the map service. Please try again later.");
                    break;
            }
        }
    }

    private String noResultsMessage(double radius) {
        int max = (int) MAX_RADIUS_KM;
        if (radius >= MAX_RADIUS_KM) {
            return "No matching restaurants found within "
                    + max
                    + " km. Try a different address or country.";
        }
        return "No matching restaurants found. Try increasing the radius.";
    }
}
