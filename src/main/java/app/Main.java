package app;

import data_access.JsonFoodDataAccessObject;
import data_access.JsonUserHistoryDataAccessObject;
import view.DailySummaryView;
import view.DietHistoryView;
import view.GenerateMealView;
import view.food_bank.FoodBankView;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Entry point for NutriTrack's persistent desktop application.
 *
 * <p>Loads the shared Food Bank and User History JSON repositories at startup.
 * If either existing file cannot be read, startup stops rather than silently
 * replacing the user's data.</p>
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            final AppBuilder appBuilder;
            try {
                initializeDemoIfRequested(
                        args, Path.of("demo"), Path.of("data"));

                JsonFoodDataAccessObject foodBank =
                        new JsonFoodDataAccessObject(Path.of("data", "food_bank.json"));
                JsonUserHistoryDataAccessObject userHistory =
                        new JsonUserHistoryDataAccessObject(
                                Path.of("data", "user_history.json"), foodBank);
                appBuilder = new AppBuilder(foodBank, userHistory);
            } catch (IOException | RuntimeException exception) {
                JOptionPane.showMessageDialog(
                        null,
                        "NutriTrack could not load its saved data.\n"
                                + "The existing files have not been replaced.\n\n"
                                + exception.getMessage(),
                        "Unable to start NutriTrack",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            FoodBankView foodBankView = appBuilder.buildFoodBankView();
            GenerateMealView generateMealView = appBuilder.buildGenerateMealView();
            DailySummaryView dailySummaryView = appBuilder.buildDailySummaryView();
            DietHistoryView dietHistoryView = appBuilder.buildDietHistoryView();

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Food Bank", foodBankView);
            tabs.addTab("Meal Generator", generateMealView);
            tabs.addTab("Daily Summary", dailySummaryView);
            tabs.addTab("Diet History", dietHistoryView);

            tabs.addChangeListener(event -> {
                if (tabs.getSelectedComponent() == foodBankView) {
                    foodBankView.refreshFoodBank();
                } else if (tabs.getSelectedComponent() == generateMealView) {
                    generateMealView.refreshIngredients();
                } else if (tabs.getSelectedComponent() == dailySummaryView) {
                    dailySummaryView.refreshSummary();
                } else if (tabs.getSelectedComponent() == dietHistoryView) {
                    dietHistoryView.refreshHistory();
                }
            });

            tabs.setSelectedComponent(dailySummaryView);

            JFrame frame = new JFrame("NutriTrack");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            frame.setSize(1100, 750);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    /**
     * Initializes demonstration data only when explicitly requested.
     *
     * @param args application command-line arguments
     * @param demoDirectory directory containing demonstration templates
     * @param dataDirectory directory containing runtime databases
     * @throws IOException if demonstration initialization fails
     */
    public static void initializeDemoIfRequested(
            String[] args, Path demoDirectory, Path dataDirectory)
            throws IOException {

        for (String argument : args) {
            if ("--demo".equals(argument)) {
                DemoDataInitializer.initialize(
                        demoDirectory, dataDirectory);
                return;
            }
        }
    }
}
