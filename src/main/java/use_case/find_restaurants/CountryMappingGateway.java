package use_case.find_restaurants;

import java.util.Set;

/** Gives the OpenStreetMap cuisine tags that match each country's food. */
public interface CountryMappingGateway {
    /**
     * Returns the OpenStreetMap cuisine tags for a country's food.
     *
     * @param isoCode the country's ISO code
     * @return the tags, or an empty set if the country has none
     */
    Set<String> osmTagsFor(String isoCode);
}
