package view.shared_components;

import entity.NutritionTotals;
import entity.FoodPortion;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that slot editing and disclosure controls remain independent. */
class MealDisplayPanelEditingTest {
    @Test
    void plannedSwapUsesTheClickedSlotAndLeavesDisclosureUntouched() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MealDisplayPanel panel = new MealDisplayPanel("Planned");
            AtomicReference<String> selectedSlot = new AtomicReference<>();
            panel.setSwapMealAction(selectedSlot::set);
            panel.setEditingEnabled(true);
            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            List<MealDisplayData> meals = List.of(
                    new MealDisplayData("breakfast", "Breakfast", List.of(), zero),
                    new MealDisplayData("lunch", "Lunch", List.of(), zero));
            panel.updateData(meals, zero);

            JButton swapLunch = findButton(panel, "Swap planned meal from Lunch");
            JButton disclosure = findButtonWithText(panel, "▶");
            assertNotNull(swapLunch);
            assertTrue(swapLunch.isEnabled());
            swapLunch.doClick();
            assertEquals("lunch", selectedSlot.get());
            assertEquals("▶", disclosure.getText());

            panel.setEditingEnabled(false);
            panel.updateData(meals, zero);
            assertNull(findButton(panel, "Swap planned meal from Lunch"));
            assertNotNull(findButtonWithText(panel, "▶"));
        });
    }

    @Test
    void removesFoodOnlyFromTheClickedMealAndKeepsDisclosureIndependent() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MealDisplayPanel panel = new MealDisplayPanel("Planned");
            AtomicReference<String> selectedSlot = new AtomicReference<>();
            panel.setRemoveFoodAction(selectedSlot::set);
            panel.setEditingEnabled(true);
            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            FoodPortion rice = new FoodPortion("rice", "Rice", 80, zero);
            List<MealDisplayData> meals = List.of(
                    new MealDisplayData("breakfast", "Breakfast", List.of(rice), zero),
                    new MealDisplayData("lunch", "Lunch", List.of(), zero));
            panel.updateData(meals, zero);

            JButton removeBreakfast = findButton(panel, "Remove food from Breakfast");
            JButton removeLunch = findButton(panel, "Remove food from Lunch");
            JButton disclosure = findButtonWithText(panel, "▶");
            assertNotNull(removeBreakfast);
            assertTrue(removeBreakfast.isEnabled());
            assertNotNull(removeLunch);
            assertFalse(removeLunch.isEnabled());
            removeBreakfast.doClick();
            assertEquals("breakfast", selectedSlot.get());
            assertEquals("▶", disclosure.getText());

            panel.setEditingEnabled(false);
            panel.updateData(meals, zero);
            assertNull(findButton(panel, "Remove food from Breakfast"));
            assertNotNull(findButtonWithText(panel, "▶"));
        });
    }

    @Test
    void addsFoodToTheClickedMealWithoutChangingDisclosure() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MealDisplayPanel panel = new MealDisplayPanel("Planned");
            AtomicReference<String> selectedSlot = new AtomicReference<>();
            panel.setAddFoodAction(selectedSlot::set);
            panel.setEditingEnabled(true);
            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            List<MealDisplayData> meals = List.of(
                    new MealDisplayData("breakfast", "Breakfast", List.of(), zero),
                    new MealDisplayData("lunch", "Lunch", List.of(), zero));
            panel.updateData(meals, zero);

            JButton addToLunch = findButton(panel, "Add food to Lunch");
            JButton disclosure = findButtonWithText(panel, "▶");
            assertNotNull(addToLunch);
            assertNotNull(disclosure);
            addToLunch.doClick();
            assertEquals("lunch", selectedSlot.get());
            assertEquals("▶", disclosure.getText());

            panel.setEditingEnabled(false);
            panel.updateData(meals, zero);
            assertNull(findButton(panel, "Add food to Lunch"));
            assertNotNull(findButtonWithText(panel, "▶"));
        });
    }

    @Test
    void hidesSlotControlsWithoutHidingTheMealDisclosure() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MealDisplayPanel panel = new MealDisplayPanel("Planned");
            AtomicInteger added = new AtomicInteger();
            AtomicInteger removed = new AtomicInteger();
            panel.setEditActions(new MealDisplayPanel.EditActions() {
                public void addMealSlot() {
                    added.incrementAndGet();
                }

                public void removeMealSlot() {
                    removed.incrementAndGet();
                }
            });
            panel.setEditingEnabled(true);
            panel.updateData(List.of(new MealDisplayData("breakfast", "Breakfast",
                    List.of(), new NutritionTotals(0, 0, 0, 0))),
                    new NutritionTotals(0, 0, 0, 0));

            JButton add = findButton(panel, "Add meal slot");
            JButton remove = findButton(panel, "Remove meal slot");
            assertNotNull(add);
            assertNotNull(remove);
            assertTrue(add.getParent().isVisible());
            add.doClick();
            remove.doClick();
            assertEquals(1, added.get());
            assertEquals(1, removed.get());

            panel.setEditingEnabled(false);
            assertFalse(add.getParent().isVisible());
            JButton disclosure = findButtonWithText(panel, "▼");
            assertNotNull(disclosure);
            assertTrue(disclosure.isVisible());
            disclosure.doClick();
            assertEquals("▶", disclosure.getText());
        });
    }

    @Test
    void marksPartialDishAndAggregateNutrition() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            MealDisplayPanel panel = new MealDisplayPanel("Planned");
            NutritionTotals dishNutrition = NutritionTotals.fromKnown(400.0, 20.0, null, 12.0);
            FoodPortion dish = new FoodPortion("dish-4cb7cdb7-a7fd-4c86-8e29-058d60f943dc",
                    "Salmon Bowl", 250, dishNutrition, true);
            FoodPortion rice = new FoodPortion("rice", "Rice", 80, new NutritionTotals(100, 2, 20, 0));
            NutritionTotals total = dishNutrition.add(rice.getNutrition());
            panel.updateData(List.of(new MealDisplayData("dinner", "Dinner", List.of(dish, rice), total)), total);

            JButton disclosure = findButtonWithText(panel, "▶");
            assertNotNull(disclosure);
            disclosure.doClick();

            JLabel dishName = findLabel(panel, "Salmon Bowl — 250.0 g known weight");
            JLabel foodName = findLabel(panel, "Rice — 80.0 g");
            assertNotNull(dishName);
            assertNotNull(foodName);
            assertNotNull(findLabel(dishName.getParent(), "400.0 kcal · partial nutrition"));
            assertNotNull(findLabel(foodName.getParent(), "100.0 kcal"));
            assertNotNull(findLabel(panel, "Partial nutrition: 500.0 kcal"));
        });
    }

    private static JLabel findLabel(Container root, String text) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel && text.equals(((JLabel) child).getText())) {
                return (JLabel) child;
            }
            if (child instanceof Container) {
                JLabel found = findLabel((Container) child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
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
