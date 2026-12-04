package view.components;

import entity.NutritionTotals;
import org.junit.jupiter.api.Test;
import view.components.MealDisplayData;
import view.components.MealDisplayPanel;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks that slot editing and disclosure controls remain independent. */
class MealDisplayPanelEditingTest {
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
