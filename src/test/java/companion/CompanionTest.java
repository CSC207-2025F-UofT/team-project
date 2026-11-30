package companion;

import data_access.CompanionFileStore;
import entity.Companion;
import interface_adapter.companion.CompanionPresenter;
import interface_adapter.companion.CompanionViewModel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import use_case.companion.CompanionStorage;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompanionTest {
    @TempDir Path dir;

    @Test void renameAndRejectBlankWithoutChangingState() throws Exception {
        CompanionService service = service();
        service.setUserName(" Alice ");
        assertEquals("Alice", service.getState().getUserName());
        assertThrows(IllegalArgumentException.class, () -> service.setUserName(""));
        assertThrows(IllegalArgumentException.class, () -> service.setUserName("  "));
        assertEquals("Alice", service.getState().getUserName());
    }

    @Test void interactionAndUnlocks() throws Exception {
        CompanionService service = service();
        assertEquals("I'm here with you.", service.interact());
        assertEquals(0, service.getState().getProgress());
        assertEquals("New Friend", service.stage());
        for (int i = 0; i < 3; i++) {
            assertTrue(service.completedSession("s" + i));
        }
        assertEquals("One step at a time.", service.interact());
        assertEquals("Study Buddy", service.stage());
        for (int i = 3; i < 6; i++) {
            assertTrue(service.completedSession("s" + i));
        }
        assertEquals("You can do this!", service.interact());
        assertEquals("Trusted Companion", service.stage());
        assertEquals(6, service.getState().getProgress());
    }

    @Test void duplicateAfterRestartAndPersistence() throws Exception {
        CompanionService service = service();
        service.setUserName("Nova");
        assertTrue(service.completedSession("id-1"));
        assertFalse(service.completedSession("id-1"));
        CompanionService restarted = service();
        assertEquals("Nova", restarted.getState().getUserName());
        assertEquals(1, restarted.getState().getProgress());
        assertTrue(restarted.getState().getProcessedIds().contains("id-1"));
        assertFalse(restarted.completedSession("id-1"));
        assertEquals(1, restarted.getState().getProgress());
    }

    @Test void noFileStartsNormally() throws Exception {
        assertEquals(null, service().getState().getUserName());
        assertFalse(Files.exists(dir.resolve("state")));
    }

    @Test void corruptFileIsReportedAndPreserved() throws Exception {
        Path file = dir.resolve("state");
        Files.writeString(file, "invalid");
        assertThrows(IOException.class, this::service);
        assertEquals("invalid", Files.readString(file));
    }

    @Test void failedSaveDoesNotChangeState() throws Exception {
        CompanionStorage storage = new CompanionStorage() {
            public Companion load() { return Companion.initial(); }
            public void save(Companion state) throws IOException { throw new IOException("disk failure"); }
        };
        CompanionService service = new CompanionService(storage, bound -> 0);
        assertThrows(IOException.class, () -> service.setUserName("Alice"));
        assertThrows(IOException.class, () -> service.completedSession("id"));
        assertEquals(null, service.getState().getUserName());
        assertEquals(0, service.getState().getProgress());
        assertTrue(service.getState().getProcessedIds().isEmpty());
    }

    @Test void presenterDeliversSnapshotOnEdt() throws Exception {
        CompanionService service = service();
        service.setUserName("Nova");
        service.completedSession("id");
        AtomicReference<CompanionViewModel> result = new AtomicReference<>();
        AtomicReference<Boolean> onEdt = new AtomicReference<>();
        new CompanionPresenter(model -> {
            result.set(model);
            onEdt.set(SwingUtilities.isEventDispatchThread());
        }).present(service, "Well done!");
        SwingUtilities.invokeAndWait(() -> { });
        assertEquals("Nova", result.get().userName);
        assertEquals(1, result.get().progress);
        assertEquals("New Friend", result.get().stage);
        assertEquals("Well done!", result.get().message);
        assertTrue(onEdt.get());
    }


    @Test void personalizedDialogueAndGenericDialogue() throws Exception {
        CompanionService service = new CompanionService(new CompanionFileStore(dir.resolve("state")), bound -> 0);
        assertEquals("Hello, friend!", service.interact());
        assertEquals("Nice work!", service.encouragement());
        service.setUserName(" Serena ");
        assertEquals("Hello, Serena!", service.interact());
        assertEquals("Nice work, Serena.", service.encouragement());
        assertEquals(0, service.getState().getProgress());
    }

    @Test void oldSaveDoesNotBecomeUserName() throws Exception {
        Path file = dir.resolve("state");
        Files.writeString(file, "version=1\nname=U2VyZW5h\nprogress=1\nid.0=c2Vzc2lvbg==\n");
        CompanionService service = service();
        assertEquals(null, service.getState().getUserName());
        assertEquals(1, service.getState().getProgress());
        assertFalse(service.completedSession("session"));
        service.setUserName("Alex");
        CompanionService restarted = service();
        assertEquals("Alex", restarted.getState().getUserName());
        assertEquals(1, restarted.getState().getProgress());
        assertFalse(restarted.completedSession("session"));
    }

    @Test void savedStateWithoutUserNameStaysUnset() throws Exception {
        CompanionService service = service();
        assertTrue(service.completedSession("session"));
        CompanionService restarted = service();
        assertEquals(null, restarted.getState().getUserName());
        assertEquals(1, restarted.getState().getProgress());
        assertFalse(restarted.completedSession("session"));
    }

    private CompanionService service() throws IOException {
        return new CompanionService(new CompanionFileStore(dir.resolve("state")), bound -> bound - 1);
    }
}
