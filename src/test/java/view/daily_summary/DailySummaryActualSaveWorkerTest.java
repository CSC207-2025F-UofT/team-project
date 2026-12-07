package view.daily_summary;

import entity.NutritionTotals;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionController;
import interface_adapter.actual_meal.actual_portion.add_actual_portion.AddActualPortionViewModel;
import interface_adapter.daily_summary.DailySummaryController;
import interface_adapter.daily_summary.DailySummaryViewModel;
import org.junit.jupiter.api.Test;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputData;
import use_case.daily_summary.MealSummaryData;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Checks that Actual saves leave the EDT responsive and serialize edits. */
class DailySummaryActualSaveWorkerTest {
    @Test
    void restoresEditingAfterSuccessfulSave() throws Exception {
        verifyDelayedSave(true);
    }

    @Test
    void restoresEditingAfterFailedSave() throws Exception {
        verifyDelayedSave(false);
    }

    private static void verifyDelayedSave(boolean success) throws Exception {
        CountDownLatch saving = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger commands = new AtomicInteger();
        AtomicReference<DailySummaryView> viewRef = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            DailySummaryViewModel model = new DailySummaryViewModel();
            DailySummaryView view = new DailySummaryView(
                    new DailySummaryController(input -> { }), model);
            view.configureActualFoodAdding(new AddActualPortionController(
                    new AddActualPortionInputBoundary() {
                        @Override
                        public void loadFoods() { }

                        @Override
                        public void execute(AddActualPortionInputData inputData) { }
                    }), new AddActualPortionViewModel());

            NutritionTotals zero = new NutritionTotals(0, 0, 0, 0);
            MealSummaryData meal = new MealSummaryData(
                    "breakfast", "Breakfast", List.of(), List.of(), zero, zero);
            model.setSuccessResult(LocalDate.now(), List.of(), List.of(meal),
                    zero, zero, false);
            viewRef.set(view);

            assertNotNull(findButton(view, "Add food to Breakfast"));
            assertTrue(view.startActualMutation(() -> {
                saving.countDown();
                try {
                    if (!release.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting to finish save");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(exception);
                }
                commands.incrementAndGet();
            }, () -> success, () -> success ? "Saved." : "Save failed."));
            assertNull(findButton(view, "Add food to Breakfast"));
            assertFalse(view.startActualMutation(commands::incrementAndGet,
                    () -> true, () -> "Unexpected second save"));
        });

        try {
            assertTrue(saving.await(2, TimeUnit.SECONDS));
            // A pending save must not prevent the event-dispatch thread from running.
            SwingUtilities.invokeAndWait(() -> assertNull(
                    findButton(viewRef.get(), "Add food to Breakfast")));
        } finally {
            release.countDown();
        }

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            AtomicReference<JButton> restored = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> restored.set(
                    findButton(viewRef.get(), "Add food to Breakfast")));
            if (restored.get() != null) {
                assertEquals(1, commands.get());
                return;
            }
            Thread.sleep(10);
        }
        fail("Actual editing controls were not restored after the save");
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
}
