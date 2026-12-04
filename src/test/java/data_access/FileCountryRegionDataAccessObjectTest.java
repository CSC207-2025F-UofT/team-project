package data_access;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FileCountryRegionDataAccessObject: every country has a name and one of the six regions.
 */
class FileCountryRegionDataAccessObjectTest {

    private final FileCountryRegionDataAccessObject countries =
            new FileCountryRegionDataAccessObject(new CountryMapping());

    @Test
    void everyCountryHasARegion() {
        final Map<String, String> names = countries.getCountryNamesByCode();
        final Map<String, String> regions = countries.getRegionByCode();

        assertEquals(names.keySet(), regions.keySet());
    }

    @Test
    void onlyTheSixAgreedRegionsAreUsed() {
        final Set<String> expected = Set.of("Africa", "Asia", "Europe", "North America",
                "South America", "Oceania");

        assertEquals(expected, new HashSet<>(countries.getRegionByCode().values()));
    }

    @Test
    void knownCountriesHaveTheRightRegion() {
        assertEquals("Japan", countries.getCountryNamesByCode().get("JPN"));
        assertEquals("Asia", countries.getRegionByCode().get("JPN"));
        assertEquals("Europe", countries.getRegionByCode().get("ITA"));
    }
}
