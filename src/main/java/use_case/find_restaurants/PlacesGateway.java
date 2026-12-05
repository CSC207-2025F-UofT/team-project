package use_case.find_restaurants;

import entities.Restaurant;
import java.util.List;
import java.util.Set;

/** Finds restaurants near a point. */
public interface PlacesGateway {
    /**
     * Finds restaurants near a point that match any of the cuisine tags.
     *
     * @param center the point to search around
     * @param radiusKm how far to search, in km
     * @param cuisineTags the OpenStreetMap cuisine tags to match
     * @return the matching restaurants
     * @throws GatewayException if the search service fails
     */
    List<Restaurant> findNearby(Coordinates center, double radiusKm, Set<String> cuisineTags)
            throws GatewayException;
}
