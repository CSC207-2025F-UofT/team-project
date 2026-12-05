package view;

import data_access.CompanionFileStore;
import entity.Companion;
import entity.WeatherCity;
import entity.WeatherReading;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherPresenter;
import interface_adapter.weather.WeatherViewModel;
import java.awt.Component;
import java.awt.Container;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import use_case.companion.CompanionStorage;
import use_case.weather.WeatherCityStore;
import use_case.weather.WeatherGateway;
import use_case.weather.WeatherInteractor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WelcomeSetupTest {
    @TempDir Path directory;

    private static final class Cities implements WeatherCityStore, WeatherGateway {
        WeatherCity saved;
        boolean fail;
        boolean searchFail;
        boolean denied;
        public Optional<WeatherCity> load() { return Optional.ofNullable(saved); }
        public void save(WeatherCity city) throws IOException {
            if (fail) {
                throw new IOException("storage unavailable");
            }
            if (denied) {
                throw new SecurityException("access denied");
            }
            saved = city;
        }
        public List<WeatherCity> findCities(String query) throws WeatherGateway.Failure {
            if (searchFail) {
                throw new WeatherGateway.Failure("offline", null);
            }
            return List.of(new WeatherCity("Springfield", "Illinois", "US", 39, -89),
                    new WeatherCity("Springfield", "Ontario", "Canada", 43, -80));
        }
        public WeatherReading currentWeather(WeatherCity city) {
            return new WeatherReading(WeatherReading.Condition.CLOUDY, 12);
        }
    }

    private final class Rig implements AutoCloseable {
        final Cities cities = new Cities();
        final BlockingQueue<Runnable> worker = new LinkedBlockingQueue<>();
        final CountDownLatch finished = new CountDownLatch(1);
        final CountDownLatch presented = new CountDownLatch(1);
        final CompanionService service;
        final CompanionController companion;
        final WeatherViewModel model = new WeatherViewModel();
        final WeatherController weather;
        final WeatherPanel weatherPanel;
        final WelcomeSetup setup;

        Rig(CompanionStorage storage, String savedName, boolean hasCity) throws Exception {
            service = new CompanionService(storage, bound -> 0);
            companion = new CompanionController(service, new CompanionPresenter(output -> presented.countDown()));
            WeatherInteractor interactor = new WeatherInteractor(cities, cities,
                    new WeatherPresenter(model, SwingUtilities::invokeLater));
            weather = new WeatherController(interactor, worker::add);
            AtomicReference<WeatherPanel> weatherRef = new AtomicReference<>();
            AtomicReference<WelcomeSetup> setupRef = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                weatherRef.set(new WeatherPanel(weather, model, scene -> { }));
                setupRef.set(new WelcomeSetup(savedName, hasCity, companion, weather, model,
                        weatherRef.get(), finished::countDown));
            });
            weatherPanel = weatherRef.get();
            setup = setupRef.get();
        }

        void runWeather() throws Exception {
            Runnable action = worker.poll(5, TimeUnit.SECONDS);
            assertNotNull(action);
            action.run();
            SwingUtilities.invokeAndWait(() -> { });
        }

        public void close() throws Exception {
            SwingUtilities.invokeAndWait(() -> {
                setup.close();
                weatherPanel.close();
            });
            companion.close();
        }
    }

    @Test
    void validatesNameAndLaterSavesWithoutChangingExistingCity() throws Exception {
        try (Rig rig = new Rig(new CompanionFileStore(directory.resolve("companion")), "Old", true)) {
            WeatherCity previous = new WeatherCity("Old City", "", "CA", 42, -80);
            rig.cities.saved = previous;
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-name").setText("  ");
                button(rig.setup, "welcome-city-later").doClick(0);
                assertTrue(label(rig.setup, "welcome-name-error").getText().contains("enter your name"));
                assertEquals(1, rig.finished.getCount());
                field(rig.setup, "welcome-name").setText("Serena");
                button(rig.setup, "welcome-city-later").doClick(0);
            });
            assertTrue(rig.finished.await(5, TimeUnit.SECONDS));
            assertEquals("Serena", new CompanionFileStore(directory.resolve("companion")).load().getUserName());
            assertEquals(previous, rig.cities.saved);
            assertTrue(rig.worker.isEmpty());
        }
    }

    @Test
    void selectedCityIsSavedAfterNameAndEditingQueryClearsOldResult() throws Exception {
        try (Rig rig = new Rig(new CompanionFileStore(directory.resolve("companion")), null, false)) {
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-name").setText("Serena");
                field(rig.setup, "welcome-city").setText("Springfield");
                button(rig.setup, "welcome-search").doClick(0);
                assertFalse(button(rig.setup, "welcome-search").isEnabled());
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                JComboBox<?> results = (JComboBox<?>) find(rig.setup, "welcome-choices");
                assertEquals(2, results.getItemCount());
                assertTrue(results.getItemAt(1).toString().contains("Ontario"));
                results.setSelectedIndex(1);
                field(rig.setup, "welcome-city").setText("Other");
                assertNull(results.getSelectedItem());
                button(rig.setup, "welcome-continue").doClick(0);
                assertTrue(label(rig.setup, "welcome-status").getText().contains("select"));
                field(rig.setup, "welcome-city").setText("Springfield");
                button(rig.setup, "welcome-search").doClick(0);
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                ((JComboBox<?>) find(rig.setup, "welcome-choices")).setSelectedIndex(1);
                button(rig.setup, "welcome-continue").doClick(0);
            });
            rig.runWeather();
            assertTrue(rig.finished.await(5, TimeUnit.SECONDS));
            assertEquals("Ontario", rig.cities.saved.getRegion());
            assertEquals("Serena", rig.service.getState().getUserName());
        }
    }

    @Test
    void staleSearchResultsAreDiscardedWhenTheQueryChanges() throws Exception {
        try (Rig rig = new Rig(new CompanionFileStore(directory.resolve("stale")), null, false)) {
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-city").setText("Springfield");
                button(rig.setup, "welcome-search").doClick(0);
                field(rig.setup, "welcome-city").setText("Different");
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                assertFalse(find(rig.setup, "welcome-choices").isVisible());
                assertTrue(label(rig.setup, "welcome-status").getText().contains("Search again"));
            });
        }
    }

    @Test
    void failedSearchAllowsRetryOrSettingCityLater() throws Exception {
        try (Rig rig = new Rig(new CompanionFileStore(directory.resolve("offline")), null, false)) {
            rig.cities.searchFail = true;
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-name").setText("Serena");
                field(rig.setup, "welcome-city").setText("Springfield");
                button(rig.setup, "welcome-search").doClick(0);
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                assertTrue(label(rig.setup, "welcome-status").getText().contains("unavailable"));
                assertTrue(button(rig.setup, "welcome-search").isEnabled());
                assertTrue(button(rig.setup, "welcome-city-later").isEnabled());
                button(rig.setup, "welcome-city-later").doClick(0);
            });
            assertTrue(rig.finished.await(5, TimeUnit.SECONDS));
            assertNull(rig.cities.saved);
            assertEquals("Serena", rig.service.getState().getUserName());
        }
    }

    @Test
    void nameOrCitySaveFailureDoesNotEnterAndKeepsInputs() throws Exception {
        CompanionStorage failure = new CompanionStorage() {
            public Companion load() { return Companion.initial(); }
            public void save(Companion value) throws IOException { throw new IOException("disk failure"); }
        };
        try (Rig rig = new Rig(failure, null, false)) {
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-name").setText("Serena");
                button(rig.setup, "welcome-city-later").doClick(0);
            });
            assertTrue(rig.presented.await(5, TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(() -> { });
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(1, rig.finished.getCount());
                assertTrue(label(rig.setup, "welcome-name-error").getToolTipText().contains("disk failure"));
                assertEquals("Serena", field(rig.setup, "welcome-name").getText());
            });
        }
        try (Rig rig = new Rig(new CompanionFileStore(directory.resolve("other")), null, false)) {
            rig.cities.denied = true;
            SwingUtilities.invokeAndWait(() -> {
                field(rig.setup, "welcome-name").setText("Serena");
                field(rig.setup, "welcome-city").setText("Springfield");
                button(rig.setup, "welcome-search").doClick(0);
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                ((JComboBox<?>) find(rig.setup, "welcome-choices")).setSelectedIndex(0);
                button(rig.setup, "welcome-continue").doClick(0);
            });
            rig.runWeather();
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(1, rig.finished.getCount());
                assertTrue(label(rig.setup, "welcome-status").getText().contains("could not be saved"));
                assertNotNull(((JComboBox<?>) find(rig.setup, "welcome-choices")).getSelectedItem());
                assertEquals("Serena", field(rig.setup, "welcome-name").getText());
            });
        }
    }

    private static JButton button(Container parent, String name) { return (JButton) find(parent, name); }
    private static JTextField field(Container parent, String name) { return (JTextField) find(parent, name); }
    private static JLabel label(Container parent, String name) { return (JLabel) find(parent, name); }
    private static Component find(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (name.equals(child.getName())) {
                return child;
            }
            if (child instanceof Container) {
                Component result = find((Container) child, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
