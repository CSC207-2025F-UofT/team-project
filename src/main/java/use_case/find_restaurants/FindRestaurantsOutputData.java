package use_case.find_restaurants;

import java.util.List;

/** The output of the Find Restaurants use case. */
public class FindRestaurantsOutputData {
    private final String matchedLocation;
    private final List<RestaurantResult> results;

    /**
     * Creates the output.
     *
     * @param matchedLocation the readable name of the search centre
     * @param results the restaurants found, nearest first
     */
    public FindRestaurantsOutputData(String matchedLocation, List<RestaurantResult> results) {
        this.matchedLocation = matchedLocation == null ? "" : matchedLocation;
        this.results = List.copyOf(results);
    }

    /**
     * Creates the output with no search-centre name.
     *
     * @param results the restaurants found, nearest first
     */
    public FindRestaurantsOutputData(List<RestaurantResult> results) {
        this("", results);
    }

    /**
     * Returns the readable name of the search centre.
     *
     * @return the name, or an empty string
     */
    public String matchedLocation() {
        return matchedLocation;
    }

    /**
     * Returns the restaurants found.
     *
     * @return the restaurants, nearest first
     */
    public List<RestaurantResult> results() {
        return results;
    }

    /** One restaurant in the results. */
    public static class RestaurantResult {
        private final String name;
        private final String address;
        private final List<String> matchingTags;
        private final double distanceKm;

        /**
         * Creates a result.
         *
         * @param name the restaurant's name
         * @param address the restaurant's address
         * @param matchingTags the cuisine tags that matched
         * @param distanceKm the distance from the search centre, in km
         */
        public RestaurantResult(
                String name, String address, List<String> matchingTags, double distanceKm) {
            this.name = name;
            this.address = address;
            this.matchingTags = List.copyOf(matchingTags);
            this.distanceKm = distanceKm;
        }

        /**
         * Returns the restaurant's name.
         *
         * @return the name
         */
        public String name() {
            return name;
        }

        /**
         * Returns the restaurant's address.
         *
         * @return the address
         */
        public String address() {
            return address;
        }

        /**
         * Returns the cuisine tags that matched.
         *
         * @return the matching tags
         */
        public List<String> matchingTags() {
            return matchingTags;
        }

        /**
         * Returns the distance from the search centre.
         *
         * @return the distance in km
         */
        public double distanceKm() {
            return distanceKm;
        }
    }
}
