package data_access.weather;

import entity.WeatherCity;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PropertiesWeatherCityStoreTest {
    @TempDir
    private Path directory;

    @Test
    void missingFileIsAnEmptyChoiceWithoutCreatingFiles() throws Exception {
        Path file = directory.resolve("weather-city.properties");
        assertFalse(new PropertiesWeatherCityStore(file).load().isPresent());
        assertFalse(Files.exists(file));
    }

    @Test
    void savesReplacesAndReloadsUnicodeCityWithCoordinatesFromNewStore() throws Exception {
        Path file = directory.resolve("weather/weather-city.properties");
        PropertiesWeatherCityStore store = new PropertiesWeatherCityStore(file);
        store.save(new WeatherCity("Toronto", "Ontario", "Canada", 43.7, -79.4));
        store.save(new WeatherCity("Québec", "Québec", "Canada", 46.8, -71.2));
        WeatherCity restored = new PropertiesWeatherCityStore(file).load().orElseThrow();
        assertEquals("Québec", restored.getName());
        assertEquals("Québec", restored.getRegion());
        assertEquals("Canada", restored.getCountry());
        assertEquals(46.8, restored.getLatitude());
        assertEquals(-71.2, restored.getLongitude());
        try (var files = Files.list(file.getParent())) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void invalidPreferencesAreReportedAndLeftUntouched() throws Exception {
        Path file = directory.resolve("weather-city.properties");
        String badData = "name=Toronto\nlatitude=NaN\nlongitude=-79.4\n";
        Files.writeString(file, badData);
        assertThrows(IOException.class, () -> new PropertiesWeatherCityStore(file).load());
        assertEquals(badData, Files.readString(file));
    }
}
