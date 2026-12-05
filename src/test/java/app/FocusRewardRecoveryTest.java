package app;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import entity.Companion;
import entity.FocusSession;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import use_case.companion.CompanionStorage;
import use_case.focus.FocusCompletionNotificationException;
import use_case.focus.FocusTimerService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FocusRewardRecoveryTest {
    @TempDir
    private Path folder;

    @Test
    void restartRecoversOnlyNewMissedRewardAndRepeatingItDoesNotAddPoints() throws Exception {
        Path history = folder.resolve("focus.txt");
        Path luna = folder.resolve("companion.properties");
        FocusSessionFileRepository repository = new FocusSessionFileRepository(history);
        repository.saveSessions(List.of(new FocusSession("legacy", 60, LocalDateTime.now())));
        CompanionStorage unavailable = new CompanionStorage() {
            @Override
            public Companion load() {
                return Companion.initial();
            }

            @Override
            public void save(Companion state) throws IOException {
                throw new IOException("temporarily unwritable");
            }
        };
        CompanionService firstCompanion = new CompanionService(unavailable, bound -> 0);
        AtomicLong clock = new AtomicLong();
        FocusTimerService timer = new FocusTimerService(repository, session -> {
            try {
                firstCompanion.completedSession(session.getId());
            } catch (IOException failure) {
                throw new IllegalStateException(failure);
            }
        }, clock::get);
        timer.setDuration(1);
        timer.start();
        clock.set(TimeUnit.MINUTES.toNanos(1));
        assertThrows(FocusCompletionNotificationException.class, timer::tick);
        assertFalse(timer.hasPendingSave());
        assertEquals(0, firstCompanion.getState().getProgress());

        FocusTimerService reopened = new FocusTimerService(new FocusSessionFileRepository(history));
        String earnedId = reopened.getSessions().get(1).getId();
        assertFalse(reopened.getSessions().get(0).isRewardEligible());
        assertTrue(reopened.getSessions().get(1).isRewardEligible());
        CompanionFileStore store = new CompanionFileStore(luna);
        CompanionService realCompanion = new CompanionService(store, bound -> 0);
        CountDownLatch updates = new CountDownLatch(2);
        try (CompanionController controller = new CompanionController(realCompanion,
                new CompanionPresenter(view -> updates.countDown()))) {
            FocusRewards.recover(reopened, controller, true);
            FocusRewards.recover(reopened, controller, true);
            assertTrue(updates.await(5, TimeUnit.SECONDS));
        }
        Companion persisted = new CompanionFileStore(luna).load();
        assertEquals(1, persisted.getProgress());
        assertEquals(java.util.Set.of(earnedId), persisted.getProcessedIds());
    }
}
