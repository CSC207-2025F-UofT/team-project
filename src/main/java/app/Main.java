package app;

import view.FoodBankView;
import view.MealGeneratorView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Entry point for the NutriTrack desktop application.
 *
 * <p>Initializes the application views and configures
 * navigation between them.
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

            JTabbedPane tabs = new JTabbedPane();

            tabs.addTab("Add Food", appBuilder.buildAddFoodView());
            tabs.addTab("Food Bank", foodBankView);
            tabs.addTab("Create Plan", appBuilder.buildCreatePlanView());
            tabs.addTab("Add Planned Meal",
                    appBuilder.buildAddPlannedMealView());
            tabs.addTab("Meal Generator", mealGeneratorView);

            // Navigate to the Add Food tab when the user
            // selects Manual Entry from the Food Bank.
            foodBankView.setManualAddFoodAction(
                    () -> tabs.setSelectedIndex(0));

            // Refresh the Food Bank whenever its tab is selected.
            tabs.addChangeListener(event -> {
                if (tabs.getSelectedComponent() == foodBankView) {
                    foodBankView.refreshFoodBank();
                } else if (tabs.getSelectedComponent() == mealGeneratorView) {
                    mealGeneratorView.refreshIngredients();
                }
            });

            JFrame frame = new JFrame("NutriTrack");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(tabs);
            frame.setSize(800, 450);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
