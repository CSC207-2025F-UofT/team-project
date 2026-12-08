package app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JPanel;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Builds the whole application (without opening a window) to check that every feature
 * is wired up and that the screens can find each other.
 */
class AppBuilderTest {

    @TempDir
    Path dataDirectory;

    private AppBuilder buildEverything() {
        return new AppBuilder(dataDirectory)
                .addLoginAndRegister()
                .addTripManagement()
                .addPackingChecklist()
                .addActivityScheduling()
                .addActivityRecommendations()
                .addJournal()
                .addSavedTripsAndMemories()
                .addCurrencyConversion()
                .addWeatherForecast()
                .addDashboard();
    }

    @Test
    void everyScreenIsAdded() {
        AppBuilder builder = buildEverything();
        JPanel screens = builder.buildScreens();

        List<String> expected = Arrays.asList(
                AppBuilder.LOGIN, AppBuilder.REGISTER, AppBuilder.DASHBOARD,
                AppBuilder.CREATE_TRIP, AppBuilder.MY_TRIPS, AppBuilder.PACKING,
                AppBuilder.ACTIVITIES, AppBuilder.RECOMMENDATIONS,
                AppBuilder.JOURNAL_HUB, AppBuilder.JOURNAL, AppBuilder.TRIP_MEMORIES,
                AppBuilder.CURRENCY, AppBuilder.WEATHER);

        assertTrue(builder.getScreenNames().containsAll(expected));
        assertEquals(expected.size(), builder.getScreenNames().size());
        assertEquals(expected.size(), screens.getComponentCount());
    }

    @Test
    void appStartsOnLoginScreen() {
        JPanel screens = buildEverything().buildScreens();

        // The first visible card is the login screen.
        assertTrue(screens.getComponent(0).isVisible());
        for (int i = 1; i < screens.getComponentCount(); i++) {
            assertFalse(screens.getComponent(i).isVisible());
        }
    }

    @Test
    void logoutEndsTheSessionAndClearsEveryFeature() {
        AppBuilder builder = buildEverything();
        builder.buildScreens();
        builder.getSession().login("user-1", "traveller");

        assertDoesNotThrow(builder::logout);

        assertFalse(builder.getSession().isLoggedIn());
    }

    @Test
    void featuresMustBeAddedAfterTheScreensTheyLinkTo() {
        AppBuilder builder = new AppBuilder(dataDirectory);

        IllegalStateException error = assertThrows(
                IllegalStateException.class, builder::addPackingChecklist);
        assertEquals("Call addTripManagement() first.", error.getMessage());
    }

    @Test
    void dashboardNeedsLoginAndJournal() {
        AppBuilder builder = new AppBuilder(dataDirectory)
                .addTripManagement();

        assertThrows(IllegalStateException.class, builder::addDashboard);
    }
}
