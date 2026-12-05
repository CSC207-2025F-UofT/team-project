package use_case.focus;

import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import entity.FocusSession;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.companion.CompanionService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FocusLunaIntegrationTest {
    @TempDir Path directory;
    private final AtomicLong clock = new AtomicLong();

    private static final class Repository implements FocusSessionRepository {
        private List<FocusSession> saved = new ArrayList<>();
        private boolean failSave;
        private String firstAttemptId;

        @Override
        public void saveSessions(List<FocusSession> sessions) {
            if (failSave) {
                firstAttemptId = sessions.get(sessions.size() - 1).getId();
                throw new IllegalStateException("save failed");
            }
            saved = new ArrayList<>(sessions);
        }

        @Override
        public List<FocusSession> loadSessions() {
            return new ArrayList<>(saved);
        }
    }

    private void finish(FocusTimerService timer) {
        timer.setDuration(1);
        timer.start();
        clock.addAndGet(TimeUnit.SECONDS.toNanos(60));
        timer.tick();
    }

    @Test
    void reportsNewSessionOnceAfterSavingAndNeverForHistory() {
        Repository repo = new Repository();
        repo.saved.add(new FocusSession("old", 60, LocalDateTime.now()));
        List<String> notices = new ArrayList<>();
        FocusTimerService timer = new FocusTimerService(repo, session -> {
            assertEquals(session.getId(), repo.saved.get(repo.saved.size() - 1).getId());
            notices.add(session.getId());
        }, clock::get);
        assertTrue(notices.isEmpty());
        timer.setDuration(1);
        timer.start();
        timer.pause();
        timer.tick();
        timer.resume();
        timer.reset();
        assertTrue(notices.isEmpty());
        finish(timer);
        assertEquals(1, notices.size());
        assertEquals(timer.getSessions().get(1).getId(), notices.get(0));
        timer.tick();
        timer.pause();
        timer.resume();
        assertEquals(1, notices.size());
        new FocusTimerService(repo, session -> notices.add(session.getId()));
        assertEquals(1, notices.size());
    }


    @Test
    void realHistoryIsSavedBeforeNotificationAndNotReplayed() {
        FocusSessionFileRepository repo = new FocusSessionFileRepository(directory.resolve("history"));
        List<String> notices = new ArrayList<>();
        FocusTimerService timer = new FocusTimerService(repo, session -> {
            assertEquals(session.getId(), repo.loadSessions().get(0).getId());
            notices.add(session.getId());
        }, clock::get);
        finish(timer);
        assertEquals(1, notices.size());
        FocusTimerService reopened = new FocusTimerService(repo, session -> notices.add(session.getId()));
        assertEquals(notices.get(0), reopened.getSessions().get(0).getId());
        assertEquals(1, notices.size());
    }

    @Test
    void saveFailureDoesNotNotify() {
        Repository repo = new Repository();
        repo.failSave = true;
        List<String> notices = new ArrayList<>();
        FocusTimerService timer = new FocusTimerService(repo, s -> notices.add(s.getId()), clock::get);
        assertThrows(IllegalStateException.class, () -> finish(timer));
        assertTrue(notices.isEmpty());
        assertTrue(repo.saved.isEmpty());
        assertTrue(timer.getSessions().isEmpty());
        assertTrue(timer.hasPendingSave());
        assertEquals(TimerState.COMPLETED, timer.getState());
        assertThrows(IllegalStateException.class, timer::start);
        repo.failSave = false;
        timer.retrySave();
        assertFalse(timer.hasPendingSave());
        assertEquals(repo.firstAttemptId, repo.saved.get(0).getId());
        assertEquals(List.of(repo.firstAttemptId), notices);
        timer.retrySave();
        assertEquals(1, timer.getSessions().size());
    }

    @Test
    void listenerFailureDoesNotRepeatOrEraseSavedSession() {
        Repository repo = new Repository();
        List<String> notices = new ArrayList<>();
        FocusTimerService timer = new FocusTimerService(repo, session -> {
            notices.add(session.getId());
            throw new IllegalStateException("listener failed");
        }, clock::get);
        assertThrows(FocusCompletionNotificationException.class, () -> finish(timer));
        assertEquals(1, repo.saved.size());
        assertEquals(repo.saved.get(0).getId(), notices.get(0));
        timer.tick();
        assertEquals(1, notices.size());
    }

    @Test
    void realControllerAwardsOnceForFocusCompletionAndDuplicate() throws Exception {
        Repository repo = new Repository();
        CompanionService companion = new CompanionService(
                new CompanionFileStore(directory.resolve("companion")), bound -> 0);
        CountDownLatch updates = new CountDownLatch(2);
        CompanionController controller = new CompanionController(companion,
                new CompanionPresenter(model -> updates.countDown()));
        try {
            FocusTimerService timer = new FocusTimerService(repo,
                    session -> controller.completedSession(session.getId()), clock::get);
            finish(timer);
            String id = repo.saved.get(0).getId();
            controller.completedSession(id);
            assertTrue(updates.await(5, TimeUnit.SECONDS));
            assertEquals(1, companion.getState().getProgress());
            assertTrue(companion.getState().getProcessedIds().contains(id));
            assertFalse(companion.completedSession(id));
            CompanionService restarted = new CompanionService(
                    new CompanionFileStore(directory.resolve("companion")), bound -> 0);
            assertFalse(restarted.completedSession(id));
            assertEquals(1, restarted.getState().getProgress());
        } finally {
            controller.close();
        }
    }
}
