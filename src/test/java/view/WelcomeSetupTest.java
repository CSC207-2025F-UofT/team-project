package view;

import data_access.CompanionFileStore;
import entity.WeatherCity;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import interface_adapter.weather.WeatherController;
import interface_adapter.weather.WeatherViewModel;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import use_case.weather.WeatherInputBoundary;
import use_case.weather.WeatherInputData;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WelcomeSetupTest {
    @TempDir Path directory;

    @Test
    void requiresSavedValidUserNameAndAllowsCityToBeDeferred() throws Exception {
        CompanionService service = new CompanionService(
                new CompanionFileStore(directory.resolve("companion")), bound -> 0);
        AtomicReference<WelcomeSetup> panel = new AtomicReference<>();
        CountDownLatch invalid = new CountDownLatch(1);
        CountDownLatch saved = new CountDownLatch(1);
        CompanionController controller = new CompanionController(service,
                new CompanionPresenter(model -> {
                    panel.get().display(model);
                    if (model.userName == null) {
                        invalid.countDown();
                    } else if ("Serena".equals(model.userName)) {
                        saved.countDown();
                    }
                }));
        WeatherInputBoundary weatherInput = new WeatherInputBoundary() {
            public void search(WeatherInputData input) { }
            public void select(WeatherCity city) { }
            public void restore() { }
        };
        try {
            SwingUtilities.invokeAndWait(() -> {
                WeatherPanel weather = new WeatherPanel(new WeatherController(weatherInput, Runnable::run),
                        new WeatherViewModel(), scene -> { });
                panel.set(new WelcomeSetup(true, true, controller, weather, () -> { }));
                button(panel.get(), "welcome-city-later").doClick(0);
                assertFalse(button(panel.get(), "welcome-continue").isEnabled());
                field(panel.get(), "welcome-name").setText("   ");
                button(panel.get(), "welcome-save-name").doClick(0);
            });
            assertTrue(invalid.await(5, TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(() -> {
                assertFalse(button(panel.get(), "welcome-continue").isEnabled());
                field(panel.get(), "welcome-name").setText("Serena");
                button(panel.get(), "welcome-save-name").doClick(0);
            });
            assertTrue(saved.await(5, TimeUnit.SECONDS));
            SwingUtilities.invokeAndWait(() -> assertTrue(button(panel.get(), "welcome-continue").isEnabled()));
            assertEquals("Serena", new CompanionService(
                    new CompanionFileStore(directory.resolve("companion")), bound -> 0).getState().getUserName());
        } finally {
            controller.close();
        }
    }


    @Test
    void alreadySavedInformationNeedsNoFurtherInput() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            WelcomeSetup panel = new WelcomeSetup(false, false, null, null, () -> { });
            assertTrue(button(panel, "welcome-continue").isEnabled());
        });
    }

    private static JButton button(Container parent, String name) {
        return (JButton) find(parent, name);
    }

    private static JTextField field(Container parent, String name) {
        return (JTextField) find(parent, name);
    }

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
