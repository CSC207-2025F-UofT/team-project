package app;

import javax.swing.SwingUtilities;
import java.nio.file.Paths;

/**
 * Starts Roamly. {@link AppBuilder} creates and connects every feature; data is saved
 * under the {@code data/} folder.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AppBuilder(Paths.get("data"))
                        .addLoginAndRegister()
                        .addTripManagement()
                        .addPackingChecklist()
                        .addActivityScheduling()
                        .addActivityRecommendations()
                        .addJournal()
                        .addSavedTripsAndMemories()
                        .addCurrencyConversion()
                        .addWeatherForecast()
                        .addDashboard()
                        .build()
                        .setVisible(true));
    }
}
