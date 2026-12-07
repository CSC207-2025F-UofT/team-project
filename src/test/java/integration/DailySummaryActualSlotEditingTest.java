package integration;

import entity.NutritionTotals;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionController;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionController;
import interface_adapter.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionViewModel;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionController;
import interface_adapter.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionViewModel;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotController;
import interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotViewModel;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputData;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInputData;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInputData;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInputBoundary;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInputData;
import use_case.daily_summary.MealSummaryData;
import view.daily_summary.DailySummaryView;
import view.shared_components.MealDisplayPanel;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ensures Actual slot editing appears only on today's summary. */
class DailySummaryActualSlotEditingTest {
    @Test
    void rendersDifferentPlannedAndActualSlotsWithTheSameId() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DailySummaryViewModel model = new DailySummaryViewModel();
            DailySummaryView view = new DailySummaryView(
                    new DailySummaryController(input -> { }), model);
            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            MealSummaryData planned = new MealSummaryData(
                    "slot-1", "Lunch", List.of(), List.of(), zero, zero);
            MealSummaryData actual = new MealSummaryData(
                    "slot-1", "Dinner", List.of(), List.of(), zero, zero);
            model.setSuccessResult(LocalDate.now(), List.of(planned),
                    List.of(actual), zero, zero, true);

            List<MealDisplayPanel> panels = new ArrayList<>();
            collectPanels(view, panels);
            assertEquals(2, panels.size());
            assertTrue(containsLabel(panels.get(0), "Lunch (0 items)"));
            assertFalse(containsLabel(panels.get(0), "Dinner (0 items)"));
            assertTrue(containsLabel(panels.get(1), "Dinner (0 items)"));
            assertFalse(containsLabel(panels.get(1), "Lunch (0 items)"));
        });
    }

    @Test
    void showsActualSlotControlsTodayAndHidesThemForHistory() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DailySummaryViewModel model = new DailySummaryViewModel();
            DailySummaryView view = new DailySummaryView(
                    new DailySummaryController(input -> { }), model);
            view.configureActualMealSlots(
                    new AddActualMealSlotController(input -> { }),
                    new AddActualMealSlotViewModel(),
                    new RemoveActualMealSlotController(new RemoveActualMealSlotInputBoundary() {
                        @Override
                        public void loadOptions(LocalDate date) { }

                        @Override
                        public void execute(RemoveActualMealSlotInputData inputData) { }
                    }),
                    new RemoveActualMealSlotViewModel());
            view.configureActualFoodAdding(new AddActualPortionController(
                    new AddActualPortionInputBoundary() {
                        @Override
                        public void loadFoods() { }

                        @Override
                        public void execute(AddActualPortionInputData inputData) { }
                    }), new AddActualPortionViewModel());
            view.configureActualFoodRemoval(new RemoveActualPortionController(
                    new RemoveActualPortionInputBoundary() {
                        @Override
                        public void loadOptions(LocalDate date, String slotId) { }

                        @Override
                        public void execute(RemoveActualPortionInputData inputData) { }
                    }), new RemoveActualPortionViewModel());
            view.configureActualFoodChanging(new ChangeActualPortionController(
                    new ChangeActualPortionInputBoundary() {
                        @Override
                        public void loadOptions(LocalDate date, String slotId) { }

                        @Override
                        public void execute(ChangeActualPortionInputData inputData) { }
                    }), new ChangeActualPortionViewModel());

            List<MealDisplayPanel> panels = new ArrayList<>();
            collectPanels(view, panels);
            assertEquals(2, panels.size());
            MealDisplayPanel actualPanel = panels.get(1);
            JButton add = findButton(actualPanel, "Add meal slot");
            JButton remove = findButton(actualPanel, "Remove meal slot");
            assertNotNull(add);
            assertNotNull(remove);

            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            MealSummaryData meal = new MealSummaryData(
                    "actual-breakfast", "Breakfast", List.of(), List.of(), zero, zero);
            model.setSuccessResult(LocalDate.now(), List.of(), List.of(meal),
                    zero, zero, false);
            assertTrue(add.getParent().isVisible());
            assertTrue(remove.getParent().isVisible());
            assertNotNull(findButton(actualPanel, "Add food to Breakfast"));
            assertNotNull(findButton(actualPanel, "Remove food from Breakfast"));
            assertNotNull(findButton(actualPanel, "Change grams in Breakfast"));

            model.setSuccessResult(LocalDate.now().minusDays(1), List.of(),
                    List.of(meal), zero, zero, false);
            assertFalse(add.getParent().isVisible());
            assertFalse(remove.getParent().isVisible());
            assertNull(findButton(actualPanel, "Add food to Breakfast"));
            assertNull(findButton(actualPanel, "Remove food from Breakfast"));
            assertNull(findButton(actualPanel, "Change grams in Breakfast"));

            model.setSuccessResult(LocalDate.now().plusDays(1), List.of(),
                    List.of(meal), zero, zero, false);
            assertFalse(add.getParent().isVisible());
            assertNull(findButton(actualPanel, "Add food to Breakfast"));
        });
    }

    private static void collectPanels(Container root, List<MealDisplayPanel> panels) {
        for (Component child : root.getComponents()) {
            if (child instanceof MealDisplayPanel) {
                panels.add((MealDisplayPanel) child);
            } else if (child instanceof Container) {
                collectPanels((Container) child, panels);
            }
        }
    }

    private static JButton findButton(Container root, String tooltip) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton && tooltip.equals(((JComponent) child).getToolTipText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                JButton found = findButton((Container) child, tooltip);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean containsLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return true;
            }
            if (child instanceof Container && containsLabel((Container) child, text)) {
                return true;
            }
        }
        return false;
    }
}
