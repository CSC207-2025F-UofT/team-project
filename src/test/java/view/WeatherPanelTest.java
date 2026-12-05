package view;

import data_access.weather.PropertiesWeatherCityStore;
import entity.WeatherCity;
import entity.WeatherReading;
import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherPresenter;
import interface_adapter.weather.WeatherViewModel;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.weather.WeatherGateway;
import use_case.weather.WeatherInteractor;
import use_case.weather.WeatherScene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Starts at the real Swing controls, with a queued worker and a fake external provider. */
class WeatherPanelTest {
    @TempDir
    private Path directory;

    @Test
    void searchAndChooseShowsWeatherButNextFailureRestoresDefaultAndKeepsTheSavedCity() throws Exception {
        Deque<Runnable> pending = new ArrayDeque<>();
        WeatherViewModel model = new WeatherViewModel();
        Path file = directory.resolve("weather-city.properties");
        PropertiesWeatherCityStore store = new PropertiesWeatherCityStore(file);
        WeatherPresenter presenter = new WeatherPresenter(model, SwingUtilities::invokeLater);
        WeatherInteractor interactor = new WeatherInteractor(new Service(), store, presenter);
        AtomicReference<WeatherScene> scene = new AtomicReference<>();
        AtomicReference<WeatherPanel> panel = new AtomicReference<>();
        AtomicBoolean cityConfirmed = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> panel.set(new WeatherPanel(
                new WeatherController(interactor, pending::addLast), model, value -> {
                    assertTrue(SwingUtilities.isEventDispatchThread());
                    scene.set(value);
                })));
        SwingUtilities.invokeAndWait(() -> panel.get().onCityConfirmed(() -> cityConfirmed.set(true)));
        try {
            SwingUtilities.invokeAndWait(() -> {
                query(panel.get()).setText("Québec");
                query(panel.get()).postActionEvent();
                assertFalse(button(panel.get(), "weather-search").isEnabled());
                assertTrue(status(panel.get()).contains("Searching"));
                query(panel.get()).setText("Other city");
                query(panel.get()).postActionEvent();
                assertEquals(1, pending.size(), "A second search is not queued while one is running");
            });
            pending.removeFirst().run();
            SwingUtilities.invokeAndWait(() -> {
                JComboBox<?> matches = (JComboBox<?>) find(panel.get(), "weather-choices");
                assertEquals(2, matches.getItemCount());
                assertTrue(matches.getItemAt(0).toString().contains("Quebec"));
                assertTrue(matches.getItemAt(1).toString().contains("Ontario"));
                assertNull(scene.get(), "Search should not change the existing background");
                matches.setSelectedIndex(1);
                button(panel.get(), "weather-apply").doClick(0);
            });
            pending.removeFirst().run();
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(WeatherScene.SNOW, scene.get());
                assertTrue(cityConfirmed.get(), "Only a successfully saved city completes setup");
                assertTrue(status(panel.get()).contains("Ontario"));
                assertTrue(status(panel.get()).contains("Snow"));
                assertFalse(button(panel.get(), "weather-apply").isEnabled());
                query(panel.get()).setText("Not a city");
                button(panel.get(), "weather-search").doClick(0);
            });
            pending.removeFirst().run();
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(WeatherScene.DEFAULT, scene.get());
                assertTrue(status(panel.get()).contains("No matching city"));
                assertTrue(button(panel.get(), "weather-search").isEnabled());
            });
            assertEquals("Ontario", new PropertiesWeatherCityStore(file).load().orElseThrow().getRegion());
        } finally {
            SwingUtilities.invokeAndWait(() -> panel.get().close());
        }
        assertTrue(pending.isEmpty());
    }

    private static JTextField query(WeatherPanel panel) {
        return (JTextField) find(panel, "weather-city");
    }

    private static JButton button(WeatherPanel panel, String name) {
        JButton result = (JButton) find(panel, name);
        assertNotNull(result);
        return result;
    }

    private static String status(WeatherPanel panel) {
        return ((JLabel) find(panel, "weather-status")).getText();
    }

    private static Component find(Component component, String name) {
        if (name.equals(component.getName())) {
            return component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component result = find(child, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static final class Service implements WeatherGateway {
        @Override
        public List<WeatherCity> findCities(String query) {
            assertFalse(SwingUtilities.isEventDispatchThread());
            if (!"Québec".equals(query)) {
                return List.of();
            }
            return List.of(new WeatherCity("Québec", "Quebec", "Canada", 46.8, -71.2),
                    new WeatherCity("Québec", "Ontario", "Canada", 45.4, -73.1));
        }

        @Override
        public WeatherReading currentWeather(WeatherCity city) {
            assertFalse(SwingUtilities.isEventDispatchThread());
            return new WeatherReading(WeatherReading.Condition.SNOW, -6.5);
        }
    }
}
