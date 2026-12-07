package app;

import data_access.food_bank.JsonFoodBankDataAccessObject;
import data_access.user_history.JsonUserHistoryDataAccessObject;
import entity.DailyFoodLog;
import entity.MealSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.daily_summary.DailySummaryView;
import view.shared_components.MealDisplayPanel;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies that the running Daily Summary has Actual slot controls and data. */
class AppBuilderActualMealSlotWiringTest {
    @Test
    void showsActualSlotControlsAndReadsTheSameHistory(@TempDir Path directory)
            throws Exception {
        Path historyPath = directory.resolve("user-history.json");
        JsonFoodBankDataAccessObject foodBank =
                new JsonFoodBankDataAccessObject(directory.resolve("food_bank.json"));
        JsonUserHistoryDataAccessObject history =
                new JsonUserHistoryDataAccessObject(historyPath, foodBank);
        DailyFoodLog log = new DailyFoodLog("log-1", LocalDate.now());
        log.addActualSlot(new MealSlot("actual-breakfast", "Actual Breakfast"));
        history.saveLog(log);

        SwingUtilities.invokeAndWait(() -> {
            DailySummaryView view = new AppBuilder(foodBank, history)
                    .buildDailySummaryView();
            view.refreshSummary();

            List<MealDisplayPanel> panels = new ArrayList<>();
            collectPanels(view, panels);
            assertEquals(2, panels.size());
            MealDisplayPanel actual = panels.get(1);
            assertNotNull(findButton(actual, "Add meal slot"));
            assertNotNull(findButton(actual, "Remove meal slot"));
            assertNotNull(findButton(actual, "Add food to Actual Breakfast"));
            assertNotNull(findButton(actual, "Remove food from Actual Breakfast"));
            assertNotNull(findButton(actual, "Change grams in Actual Breakfast"));
            assertTrue(containsLabel(actual, "Actual Breakfast (0 items)"));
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
            if (child instanceof JButton
                    && tooltip.equals(((JComponent) child).getToolTipText())) {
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
