package companion;

import data_access.CompanionFileStore;
import entity.Companion;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import interface_adapter.companion.CompanionViewModel;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import use_case.companion.CompanionStorage;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanionControllerTest {
    @TempDir Path dir;

    @Test
    void queuedActionsAreSavedInOrderEvenWhenClosedImmediately() throws Exception {
        CompanionFileStore store = new CompanionFileStore(dir.resolve("save"));
        CompanionService service = new CompanionService(store, count -> 0);
        CountDownLatch displayed = new CountDownLatch(4);
        List<CompanionViewModel> models = new ArrayList<>();
        CompanionController controller = new CompanionController(service,
                new CompanionPresenter(model -> {
                    assertTrue(SwingUtilities.isEventDispatchThread());
                    models.add(model);
                    displayed.countDown();
                }));
        controller.completedSession("same");
        controller.completedSession("same");
        controller.setUserName("Nova");
        controller.completedSession("other");
        controller.close();

        assertTrue(displayed.await(5, TimeUnit.SECONDS));
        Companion restored = store.load();
        assertEquals("Nova", restored.getUserName());
        assertEquals(2, restored.getProgress());
        assertTrue(restored.getProcessedIds().contains("same"));
        assertTrue(restored.getProcessedIds().contains("other"));
        assertEquals("This session was already counted.", models.get(1).message);
        assertEquals(2, models.get(3).progress);
    }

    @Test
    void failedRewardReportsFailureAndDoesNotRecordId() throws Exception {
        CompanionStorage failingStore = new CompanionStorage() {
            public Companion load() { return Companion.initial(); }
            public void save(Companion ignored) throws IOException { throw new IOException("disk failure"); }
        };
        CompanionService service = new CompanionService(failingStore, count -> 0);
        CountDownLatch displayed = new CountDownLatch(1);
        List<CompanionViewModel> models = new ArrayList<>();
        CompanionController controller = new CompanionController(service,
                new CompanionPresenter(model -> {
                    models.add(model);
                    displayed.countDown();
                }));
        controller.completedSession("id");
        controller.close();

        assertTrue(displayed.await(5, TimeUnit.SECONDS));
        assertEquals(0, service.getState().getProgress());
        assertFalse(service.getState().getProcessedIds().contains("id"));
        assertEquals(0, models.get(0).progress);
        assertTrue(models.get(0).message.contains("Could not save progress"));
    }
}
