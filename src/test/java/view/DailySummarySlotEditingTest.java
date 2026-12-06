package view;

import entity.NutritionTotals;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import interface_adapter.edit_meal_slot.AddMealSlotController;
import interface_adapter.edit_meal_slot.RemoveMealSlotController;
import interface_adapter.edit_meal_slot.MealSlotEditViewModel;
import interface_adapter.meal_planning.CreatePlanController;
import interface_adapter.meal_planning.CreatePlanViewModel;
import interface_adapter.meal_planning.AddPlannedMealController;
import interface_adapter.meal_planning.AddPlannedMealViewModel;
import interface_adapter.edit_planned_meal.RemovePlannedPortionController;
import interface_adapter.edit_planned_meal.ChangePlannedPortionController;
import interface_adapter.edit_planned_meal.SwapPlannedMealsController;
import org.junit.jupiter.api.Test;
import use_case.daily_summary.MealSummaryData;
import use_case.edit_meal.add.AddPlannedMealInputBoundary;
import use_case.edit_meal.add.AddPlannedMealInputData;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that editing is offered only for today's Daily Summary. */
class DailySummarySlotEditingTest {
    @Test
    void showsPlannedSlotActionsTodayAndHidesThemForHistory() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            DailySummaryViewModel model = new DailySummaryViewModel();
            AtomicReference<LocalDate> requestedDate = new AtomicReference<>();
            DailySummaryView view = new DailySummaryView(
                    new DailySummaryController(input -> requestedDate.set(input.getDate())),
                    model);
            view.configurePlannedMealSlots(
                    new CreatePlanController(input -> { }), new CreatePlanViewModel(),
                    new AddMealSlotController(input -> { }),
                    new RemoveMealSlotController(input -> { }),
                    new MealSlotEditViewModel());
            view.configurePlannedFoodAdding(new AddPlannedMealController(
                    new AddPlannedMealInputBoundary() {
                        public void execute(AddPlannedMealInputData input) { }
                        public void loadOptions(LocalDate date) { }
                        public void loadPortions(LocalDate date, String slotId) { }
                    }), new AddPlannedMealViewModel());
            view.configurePlannedFoodRemoval(
                    new RemovePlannedPortionController(input -> { }),
                    new AddPlannedMealViewModel());
            view.configurePlannedFoodChanging(
                    new ChangePlannedPortionController(input -> { }),
                    new AddPlannedMealViewModel());
            view.configurePlannedMealSwapping(
                    new SwapPlannedMealsController(input -> { }),
                    new AddPlannedMealViewModel());
            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            List<MealSummaryData> meals = List.of(
                    new MealSummaryData("breakfast", "Breakfast",
                            List.of(), List.of(), zero, zero),
                    new MealSummaryData("lunch", "Lunch",
                            List.of(), List.of(), zero, zero));
            JButton add = findButton(view, "Add meal slot");
            assertNotNull(add);

            model.setSuccessResult(LocalDate.now(), meals, List.of(), zero, zero, true);
            assertTrue(add.getParent().isVisible());
            assertNotNull(findButton(view, "Add food to Breakfast"));
            assertNotNull(findButton(view, "Remove food from Breakfast"));
            assertNotNull(findButton(view, "Change grams in Breakfast"));
            assertNotNull(findButton(view, "Swap planned meal from Breakfast"));

            model.setSuccessResult(LocalDate.now().plusDays(1), List.of(),
                    List.of(), zero, zero, false);
            JButton createPlan = findButton(view, "Create plan");
            assertNotNull(createPlan);
            assertTrue(createPlan.getParent().isVisible());
            JButton nextDate = findButtonWithText(view, "▶");
            assertNotNull(nextDate);
            assertTrue(nextDate.isEnabled());
            model.setSuccessResult(LocalDate.now(), meals, List.of(), zero, zero, true);
            nextDate.doClick();
            assertEquals(LocalDate.now().plusDays(1), requestedDate.get());

            model.setSuccessResult(LocalDate.now().minusDays(1), meals,
                    List.of(), zero, zero, true);
            assertFalse(add.getParent().isVisible());
            assertNull(findButton(view, "Add food to Breakfast"));
            assertNull(findButton(view, "Remove food from Breakfast"));
            assertNull(findButton(view, "Change grams in Breakfast"));
            assertNull(findButton(view, "Swap planned meal from Breakfast"));
        });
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

    private static JButton findButtonWithText(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton && text.equals(((JButton) child).getText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                JButton found = findButtonWithText((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
