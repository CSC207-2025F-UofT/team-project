package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeatherCityTest {
    @Test
    void acceptsUnicodeNamesAndCoordinatesAtBoundaries() {
        WeatherCity city = new WeatherCity("  東京  ", "", "日本", -90, 180);
        assertEquals("東京", city.getName());
        assertEquals("日本", city.getCountry());
        assertEquals(-90, city.getLatitude());
        assertEquals(180, city.getLongitude());
    }

    @Test
    void rejectsBlankNamesAndInvalidCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> new WeatherCity(" ", "", "", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new WeatherCity("City", "", "", 91, 0));
        assertThrows(IllegalArgumentException.class, () -> new WeatherCity("City", "", "", 0, Double.NaN));
    }

    @Test
    void weatherReadingRejectsNonFiniteTemperatures() {
        assertThrows(IllegalArgumentException.class,
                () -> new WeatherReading(WeatherReading.Condition.CLEAR, Double.POSITIVE_INFINITY));
    }
}
