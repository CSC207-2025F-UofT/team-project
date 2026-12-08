package app;

import interface_adapter.food_bank.import_food.ImportFoodViewModel;
import org.junit.jupiter.api.Test;
import use_case.food_bank.import_food.ExternalFoodSearchResult;
import view.food_bank.FoodBankView;
import view.food_bank.ImportFoodDialog;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingUtilities;
import javax.swing.event.TableModelEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class ImportFoodDialogLifecycleTest {

    @Test
    void lateResultStaysWithClosedDialogAndNextSearchCanBeSaved() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a desktop display");
        CountDownLatch firstSearchStarted = new CountDownLatch(1);
        CountDownLatch secondSearchStarted = new CountDownLatch(1);
        CompletableFuture<List<ExternalFoodSearchResult>> firstResponse =
                new CompletableFuture<>();
        CompletableFuture<List<ExternalFoodSearchResult>> secondResponse =
                new CompletableFuture<>();
        JFrame frame = onEdt(() -> {
            FoodBankView foodBank = new AppBuilder().buildFoodBankView(query -> {
                if ("first".equals(query)) {
                    firstSearchStarted.countDown();
                    // Simulate a provider that returns a result despite cancellation.
                    return firstResponse.orTimeout(10, TimeUnit.SECONDS).join();
                }
                secondSearchStarted.countDown();
                return secondResponse.orTimeout(10, TimeUnit.SECONDS).join();
            }, true);
            JFrame window = new JFrame();
            window.setContentPane(foodBank);
            window.setSize(1000, 700);
            window.setVisible(true);
            return window;
        });

        try {
            ImportFoodDialog first = openDialog(frame);
            search(first, "first");
            assertTrue(firstSearchStarted.await(5, TimeUnit.SECONDS));
            onEdt(() -> {
                button(first, "Cancel").doClick(0);
                return null;
            });

            ImportFoodDialog second = openDialog(frame);
            ImportFoodViewModel firstModel = searchModel(first);
            ImportFoodViewModel secondModel = searchModel(second);
            assertNotSame(firstModel, secondModel);

            CountDownLatch firstResultPublished = new CountDownLatch(1);
            CountDownLatch secondResultDisplayed = new CountDownLatch(1);
            onEdt(() -> {
                firstModel.addPropertyChangeListener(event -> firstResultPublished.countDown());
                find(second, JTable.class, table -> true).getModel().addTableModelListener(event -> {
                    if (event.getType() == TableModelEvent.INSERT) {
                        secondResultDisplayed.countDown();
                    }
                });
                return null;
            });

            search(second, "second");
            assertTrue(secondSearchStarted.await(5, TimeUnit.SECONDS));
            firstResponse.complete(food("Old result"));
            assertTrue(firstResultPublished.await(5, TimeUnit.SECONDS));
            onEdt(() -> {
                assertEquals(0, find(second, JTable.class, table -> true).getRowCount());
                return null;
            });

            secondResponse.complete(food("New result"));
            assertTrue(secondResultDisplayed.await(5, TimeUnit.SECONDS));
            onEdt(() -> {
                JTable results = find(second, JTable.class, table -> true);
                assertEquals(1, results.getRowCount());
                assertEquals("New result", results.getValueAt(0, 0));
                button(second, "Add to Food Bank").doClick(0);
                assertTrue(second.isAdded());
                return null;
            });
            onEdt(() -> {
                JTable foodBank = find(frame, JTable.class, table -> true);
                assertEquals(1, foodBank.getRowCount());
                assertEquals("New result", foodBank.getValueAt(0, 0));
                return null;
            });
        }
        finally {
            firstResponse.complete(List.of());
            secondResponse.complete(List.of());
            SwingUtilities.invokeLater(frame::dispose);
        }
    }

    private static ImportFoodDialog openDialog(JFrame frame) throws Exception {
        JMenuItem item = onEdt(() -> {
            button(frame, "+ Add Food").doClick(0);
            MenuSelectionManager menus = MenuSelectionManager.defaultManager();
            JMenuItem importItem = Arrays.stream(menus.getSelectedPath())
                    .map(element -> find(element.getComponent(), JMenuItem.class,
                            candidate -> "Auto-fill from Database".equals(candidate.getText())))
                    .filter(candidate -> candidate != null)
                    .findFirst()
                    .orElseThrow();
            menus.clearSelectedPath();
            return importItem;
        });
        SwingUtilities.invokeLater(() -> item.doClick(0));
        return onEdt(() -> Arrays.stream(frame.getOwnedWindows())
                .filter(window -> window instanceof ImportFoodDialog && window.isShowing())
                .map(ImportFoodDialog.class::cast)
                .findFirst()
                .orElseThrow());
    }

    private static void search(ImportFoodDialog dialog, String query) throws Exception {
        onEdt(() -> {
            find(dialog, JTextField.class, JTextField::isEnabled).setText(query);
            button(dialog, "Search").doClick(0);
            return null;
        });
    }

    private static ImportFoodViewModel searchModel(ImportFoodDialog dialog) throws Exception {
        // Observe publication from the disposed dialog without exposing its model in production.
        Field field = ImportFoodDialog.class.getDeclaredField("importViewModel");
        field.setAccessible(true);
        return (ImportFoodViewModel) field.get(dialog);
    }

    private static List<ExternalFoodSearchResult> food(String name) {
        return List.of(new ExternalFoodSearchResult("external-id", name, 90, 1, 20, 0));
    }

    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeLater(task);
        return task.get(5, TimeUnit.SECONDS);
    }

    private static JButton button(Component root, String text) {
        return find(root, JButton.class, button -> text.equals(button.getText()));
    }

    private static <T extends Component> T find(
            Component root, Class<T> type, Predicate<T> matches) {
        if (type.isInstance(root) && matches.test(type.cast(root))) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T match = find(child, type, matches);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
