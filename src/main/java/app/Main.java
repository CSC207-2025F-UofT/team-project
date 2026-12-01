package app;

import view.DailySummaryView;
import view.FoodBankView;
import view.MealGeneratorView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Entry point for the NutriTrack desktop application.
 *
 * <p>Initializes the application views and configures
 * navigation between them.</p>
 */
public class Main {

    /**
     * Starts the NutriTrack application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppBuilder appBuilder = new AppBuilder();

            FoodBankView foodBankView =
                    appBuilder.buildFoodBankView();
            MealGeneratorView mealGeneratorView = appBuilder.buildMealGeneratorView();

            DailySummaryView dailySummaryView =
                    appBuilder.buildDailySummaryView();

            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("Add Food", appBuilder.buildAddFoodView());
            tabs.addTab("Food Bank", foodBankView);
            tabs.addTab("Create Plan", appBuilder.buildCreatePlanView());
            tabs.addTab("Add Planned Meal",
                    appBuilder.buildAddPlannedMealView());
            tabs.addTab("Meal Generator", mealGeneratorView);

            tabs.addTab("Daily Summary", dailySummaryView);

            // Navigate to the Add Food tab when the user
            // selects Manual Entry from the Food Bank.
            foodBankView.setManualAddFoodAction(
                    () -> tabs.setSelectedIndex(0));

            // Refresh data when the corresponding tab is selected.
            tabs.addChangeListener(event -> {
                if (tabs.getSelectedComponent() == foodBankView) {
                    foodBankView.refreshFoodBank();
                } else if (tabs.getSelectedComponent() == mealGeneratorView) {
                    mealGeneratorView.refreshIngredients();
                }
                else if (tabs.getSelectedComponent() == dailySummaryView) {
                    dailySummaryView.refreshSummary();
                }
            });

            // Display today's daily summary on startup.
            tabs.setSelectedComponent(dailySummaryView);

            JFrame frame = new JFrame("NutriTrack");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            frame.setSize(1100, 750);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
