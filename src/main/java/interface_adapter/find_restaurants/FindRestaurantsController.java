package interface_adapter.find_restaurants;

import use_case.find_restaurants.FindRestaurantsInputBoundary;
import use_case.find_restaurants.FindRestaurantsInputData;

/** Controller for the Find Restaurants use case. */
public class FindRestaurantsController {
    private final FindRestaurantsInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the Find Restaurants use case
     */
    public FindRestaurantsController(FindRestaurantsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Searches near a typed address.
     *
     * @param isoCode the ISO code of the country whose food to look for
     * @param address the address to search near
     * @param radiusKm how far to search, in km
     */
    public void execute(String isoCode, String address, double radiusKm) {
        interactor.execute(new FindRestaurantsInputData(isoCode, address, radiusKm));
    }

    /**
     * Searches near the user's approximate current location.
     *
     * @param isoCode the ISO code of the country whose food to look for
     * @param radiusKm how far to search, in km
     */
    public void executeWithCurrentLocation(String isoCode, double radiusKm) {
        interactor.execute(FindRestaurantsInputData.forCurrentLocation(isoCode, radiusKm));
    }
}
