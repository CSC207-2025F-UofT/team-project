package integration;

import entity.NutritionTotals;
import interface_adapter.actual_meal.AddActualMealSlotController;
import interface_adapter.actual_meal.AddActualMealSlotViewModel;
import interface_adapter.actual_meal.RemoveActualMealSlotController;
import interface_adapter.actual_meal.RemoveActualMealSlotViewModel;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.slot.RemoveActualMealSlotInputBoundary;
import use_case.actual_meal.slot.RemoveActualMealSlotInputData;
import view.DailySummaryView;
import view.components.MealDisplayPanel;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Ensures Actual slot editing appears only on today's summary. */
class DailySummaryActualSlotEditingTest {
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

            List<MealDisplayPanel> panels = new ArrayList<>();
            collectPanels(view, panels);
            assertEquals(2, panels.size());
            MealDisplayPanel actualPanel = panels.get(1);
            JButton add = findButton(actualPanel, "Add meal slot");
            JButton remove = findButton(actualPanel, "Remove meal slot");
            assertNotNull(add);
            assertNotNull(remove);

            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            model.setSuccessResult(LocalDate.now(), List.of(), zero, zero, false);
            assertTrue(add.getParent().isVisible());
            assertTrue(remove.getParent().isVisible());

            model.setSuccessResult(LocalDate.now().minusDays(1), List.of(), zero, zero, false);
            assertFalse(add.getParent().isVisible());
            assertFalse(remove.getParent().isVisible());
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
}
