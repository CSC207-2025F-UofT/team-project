package use_case.weather;

import entity.WeatherCity;
import entity.WeatherReading;
import entity.WeatherReading.Condition;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherInteractorTest {
    private final WeatherCity quebec = new WeatherCity("Québec", "Quebec", "Canada", 46.8, -71.2);
    private final WeatherCity toronto = new WeatherCity("Toronto", "Ontario", "Canada", 43.7, -79.4);
    private final FakeGateway gateway = new FakeGateway();
    private final MemoryStore store = new MemoryStore();
    private final CapturingOutput output = new CapturingOutput();
    private final WeatherInteractor interactor = new WeatherInteractor(gateway, store, output);

    @Test
    void searchPassesUnicodeAndPublishesChoicesWithoutChangingSavedCity() {
        store.city = toronto;
        gateway.matches = List.of(quebec, toronto);
        interactor.search(new WeatherInputData("  Québec  "));
        assertEquals("Québec", gateway.query);
        assertEquals(List.of(quebec, toronto), output.choices);
        assertSame(toronto, store.city);
        assertEquals(0, gateway.forecasts);
        assertEquals(0, store.writes);
        assertEquals(1, output.notifications);
    }

    @Test
    void blankSearchDoesNotCallGatewayAndReturnsOneFailure() {
        interactor.search(new WeatherInputData("   "));
        assertTrue(output.failure.contains("Enter a city"));
        assertNull(gateway.query);
        assertEquals(1, output.notifications);
        assertEquals(0, store.writes);
    }

    @Test
    void separatesNoMatchFromUnavailableSearch() {
        interactor.search(new WeatherInputData("ZZnotacity"));
        assertTrue(output.failure.contains("No matching city"));
        gateway.offline = true;
        interactor.search(new WeatherInputData("Toronto"));
        assertTrue(output.failure.contains("search is unavailable"));
        assertEquals(2, output.notifications);
        assertEquals(0, store.writes);
    }

    @ParameterizedTest
    @CsvSource({"CLEAR,SUNNY", "CLOUDY,CLOUDY", "FOG,CLOUDY", "RAIN,RAIN",
            "THUNDERSTORM,RAIN", "SNOW,SNOW", "UNKNOWN,DEFAULT"})
    void savesVerifiedSelectionBeforeEmittingItsSemanticScene(Condition condition, WeatherScene scene) {
        gateway.reading = new WeatherReading(condition, 1.5);
        output.store = store;
        interactor.select(quebec);
        assertSame(quebec, output.savedAtPresentation);
        assertSame(quebec, output.result.getCity());
        assertSame(gateway.reading, output.result.getReading());
        assertEquals(scene, output.result.getScene());
        assertEquals(1, store.writes);
        assertEquals(1, output.notifications);
    }

    @Test
    void forecastFailureDoesNotWriteOrPublishSuccess() {
        store.city = toronto;
        gateway.offline = true;
        interactor.select(quebec);
        assertSame(toronto, store.city);
        assertEquals(0, store.writes);
        assertNull(output.result);
        assertTrue(output.failure.contains("unavailable for Québec"));
        assertEquals(1, output.notifications);
    }

    @Test
    void saveFailureKeepsPreviousSelectionAndPublishesOnlyFailure() {
        store.city = toronto;
        store.failWrite = true;
        interactor.select(quebec);
        assertEquals(1, gateway.forecasts);
        assertEquals(1, store.writes);
        assertSame(toronto, store.city);
        assertNull(output.result);
        assertTrue(output.failure.contains("could not be saved"));
        assertEquals(1, output.notifications);
    }

    @Test
    void restoreRefreshesChosenCityWithoutRewritingPreferences() {
        store.city = toronto;
        interactor.restore();
        assertEquals(1, gateway.forecasts);
        assertSame(toronto, output.result.getCity());
        assertEquals(0, store.writes);
        assertEquals(1, output.notifications);
    }

    @Test
    void noSavedChoiceDoesNotCallWeatherAndUsesDefaultRoom() {
        interactor.restore();
        assertTrue(output.defaultRoom);
        assertEquals(0, gateway.forecasts);
        assertEquals(0, store.writes);
        assertEquals(1, output.notifications);
    }

    @Test
    void unreadablePreferencesDoNotBecomeAnEmptyChoiceOrAnOverwrite() {
        store.failRead = true;
        interactor.restore();
        assertTrue(output.failure.contains("could not be read"));
        assertEquals(1, output.notifications);
        assertEquals(0, gateway.forecasts);
        assertEquals(0, store.writes);
    }

    private static final class FakeGateway implements WeatherGateway {
        private List<WeatherCity> matches = List.of();
        private String query;
        private WeatherReading reading = new WeatherReading(Condition.CLOUDY, 6.5);
        private boolean offline;
        private int forecasts;

        @Override
        public List<WeatherCity> findCities(String text) throws Failure {
            query = text;
            if (offline) {
                throw new Failure("network error", null);
            }
            return matches;
        }

        @Override
        public WeatherReading currentWeather(WeatherCity city) throws Failure {
            forecasts++;
            if (offline) {
                throw new Failure("network error", null);
            }
            return reading;
        }
    }

    private static final class MemoryStore implements WeatherCityStore {
        private WeatherCity city;
        private int writes;
        private boolean failRead;
        private boolean failWrite;

        @Override
        public Optional<WeatherCity> load() throws IOException {
            if (failRead) {
                throw new IOException("unreadable store");
            }
            return Optional.ofNullable(city);
        }

        @Override
        public void save(WeatherCity selection) throws IOException {
            writes++;
            if (failWrite) {
                throw new IOException("unwritable store");
            }
            city = selection;
        }
    }

    private static final class CapturingOutput implements WeatherOutputBoundary {
        private int notifications;
        private List<WeatherCity> choices;
        private WeatherOutputData result;
        private String failure;
        private boolean defaultRoom;
        private MemoryStore store;
        private WeatherCity savedAtPresentation;

        @Override
        public void showChoices(List<WeatherCity> cities) {
            notifications++;
            choices = cities;
        }

        @Override
        public void showWeather(WeatherOutputData weather) {
            notifications++;
            result = weather;
            if (store != null) {
                savedAtPresentation = store.city;
            }
        }

        @Override
        public void showDefault() {
            notifications++;
            defaultRoom = true;
        }

        @Override
        public void showFailure(String message) {
            notifications++;
            failure = message;
        }
    }
}
