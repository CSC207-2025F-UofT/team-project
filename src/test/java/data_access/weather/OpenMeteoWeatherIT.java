package data_access.weather;

import entity.WeatherCity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.weather.WeatherInteractor;
import use_case.weather.WeatherInputData;
import use_case.weather.WeatherOutputBoundary;
import use_case.weather.WeatherOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Explicit run only: uses the real external service and a fresh preferences file. */
class OpenMeteoWeatherIT {
    @TempDir
    private Path folder;

    @Test
    void realCitySearchAndWeatherThenNewAppReadsSavedPlaceAndRefreshes() throws Exception {
        Path file = folder.resolve("weather-city.properties");
        OpenMeteoWeatherGateway realService = new OpenMeteoWeatherGateway();
        Result firstRun = new Result();
        WeatherInteractor first = new WeatherInteractor(realService, new PropertiesWeatherCityStore(file), firstRun);
        first.search(new WeatherInputData("Toronto"));
        assertNull(firstRun.failure);
        WeatherCity city = firstRun.choices.stream()
                .filter(choice -> "Toronto".equals(choice.getName()) && "Ontario".equals(choice.getRegion()))
                .findFirst().orElseThrow();
        first.select(city);
        assertNull(firstRun.failure);
        assertNotNull(firstRun.weather);
        assertTrue(Double.isFinite(firstRun.weather.getReading().getCelsius()));
        assertTrue(Files.isRegularFile(file));
        String saved = Files.readString(file);

        Result secondRun = new Result();
        WeatherInteractor restarted = new WeatherInteractor(realService,
                new PropertiesWeatherCityStore(file), secondRun);
        restarted.restore();
        assertNull(secondRun.failure);
        assertEquals("Toronto", secondRun.weather.getCity().getName());
        assertEquals(city.getLongitude(), secondRun.weather.getCity().getLongitude());
        assertNotNull(secondRun.weather.getScene());
        assertEquals(saved, Files.readString(file));
        System.out.printf("LIVE_WEATHER_OK: Toronto, Ontario; %s,%s; condition=%s; persistence=restored%n",
                city.getLatitude(), city.getLongitude(), secondRun.weather.getReading().getCondition());
    }

    private static final class Result implements WeatherOutputBoundary {
        private List<WeatherCity> choices = List.of();
        private WeatherOutputData weather;
        private String failure;

        @Override
        public void showChoices(List<WeatherCity> cities) {
            choices = cities;
        }

        @Override
        public void showWeather(WeatherOutputData result) {
            weather = result;
        }

        @Override
        public void showDefault() {
            failure = "Unexpected empty saved choice";
        }

        @Override
        public void showFailure(String message) {
            failure = message;
        }
    }
}
