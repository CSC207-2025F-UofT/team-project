package app;

import view.DailySummaryView;
import view.GenerateMealView;
import view.food_bank.FoodBankView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Entry point for the NutriTrack desktop application.
 *
 * <p>Initializes the application views and configures
 * navigation between them.</p>
 *
 * <p>Food management is handled through the unified
 * Food Bank tab. Add Food and Edit Food are accessed
 * through modal dialogs instead of separate tabs.</p>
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
            GenerateMealView generateMealView = appBuilder.buildGenerateMealView();

            DailySummaryView dailySummaryView =
                    appBuilder.buildDailySummaryView();

            JTabbedPane tabs = new JTabbedPane();

            // Food management is handled in one tab.
            tabs.addTab("Food Bank", foodBankView);

            tabs.addTab("Create Plan",
                    appBuilder.buildCreatePlanView());

            tabs.addTab("Add Planned Meal",
                    appBuilder.buildAddPlannedMealView());
            tabs.addTab("Meal Generator", generateMealView);

            tabs.addTab("Daily Summary", dailySummaryView);

            // Refresh data when the corresponding tab is selected.
            tabs.addChangeListener(event -> {
                if (tabs.getSelectedComponent() == foodBankView) {
                    foodBankView.refreshFoodBank();
                } else if (tabs.getSelectedComponent() == generateMealView) {
                    generateMealView.refreshIngredients();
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
