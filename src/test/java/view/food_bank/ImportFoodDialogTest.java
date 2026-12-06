package view.food_bank;

import interface_adapter.food_bank.add_food.AddFoodController;
import interface_adapter.food_bank.add_food.AddFoodViewModel;
import interface_adapter.food_bank.import_food.ImportFoodController;
import interface_adapter.food_bank.import_food.ImportFoodPresenter;
import interface_adapter.food_bank.import_food.ImportFoodViewModel;
import org.junit.jupiter.api.Test;
import use_case.food_bank.import_food.ExternalFoodDataAccessInterface;
import use_case.food_bank.import_food.ImportFoodInteractor;

import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.channels.spi.AbstractInterruptibleChannel;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class ImportFoodDialogTest {

    @Test
    void cancelClosesModalDialogWhileExternalSearchIsBlocked() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires a desktop display");
        CountDownLatch searchStarted = new CountDownLatch(1);
        CountDownLatch cancellationStarted = new CountDownLatch(1);
        CountDownLatch releaseCancellation = new CountDownLatch(1);
        AtomicBoolean searchOnEdt = new AtomicBoolean();
        ExternalFoodDataAccessInterface dataAccess = query -> {
            searchOnEdt.set(SwingUtilities.isEventDispatchThread());
            new DelayedChannel(cancellationStarted, releaseCancellation)
                    .read(searchStarted);
            return List.of();
        };

        ImportFoodViewModel model = new ImportFoodViewModel();
        ImportFoodController controller = new ImportFoodController(
                new ImportFoodInteractor(dataAccess, new ImportFoodPresenter(model)));
        FutureTask<ImportFoodDialog> createDialog = new FutureTask<>(() ->
                new ImportFoodDialog(null, controller, model,
                        new AddFoodController(input -> {}), new AddFoodViewModel()));
        SwingUtilities.invokeLater(createDialog);
        ImportFoodDialog dialog = createDialog.get(5, TimeUnit.SECONDS);

        FutureTask<Void> showDialog = new FutureTask<>(() -> {
            dialog.setVisible(true);
            return null;
        });
        try {
            SwingUtilities.invokeLater(showDialog);
            SwingUtilities.invokeLater(() -> {
                find(dialog, JTextField.class, JTextField::isEnabled).setText("banana");
                button(dialog, "Search").doClick(0);
            });
            assertTrue(searchStarted.await(5, TimeUnit.SECONDS), "Search did not start");
            assertFalse(searchOnEdt.get(), "External search must run off the EDT");

            FutureTask<Boolean> cancel = new FutureTask<>(() -> {
                button(dialog, "Cancel").doClick(0);
                return dialog.isDisplayable();
            });
            SwingUtilities.invokeLater(cancel);
            assertFalse(cancel.get(2, TimeUnit.SECONDS), "Cancel must dispose the dialog");
            showDialog.get(2, TimeUnit.SECONDS);
            assertTrue(cancellationStarted.await(2, TimeUnit.SECONDS),
                    "Closing the dialog must request interruption");
        }
        finally {
            releaseCancellation.countDown();
            SwingUtilities.invokeLater(dialog::dispose);
        }
    }

    // Interrupting a thread in channel I/O can run channel cleanup on the caller.
    private static final class DelayedChannel extends AbstractInterruptibleChannel {
        private final CountDownLatch cancellationStarted;
        private final CountDownLatch releaseCancellation;

        private DelayedChannel(CountDownLatch cancellationStarted,
                               CountDownLatch releaseCancellation) {
            this.cancellationStarted = cancellationStarted;
            this.releaseCancellation = releaseCancellation;
        }

        private void read(CountDownLatch searchStarted)
                throws IOException, InterruptedException {
            begin();
            try {
                searchStarted.countDown();
                releaseCancellation.await(10, TimeUnit.SECONDS);
            }
            finally {
                end(false);
            }
        }

        @Override
        protected void implCloseChannel() {
            cancellationStarted.countDown();
            try {
                releaseCancellation.await(10, TimeUnit.SECONDS);
            }
            catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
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
