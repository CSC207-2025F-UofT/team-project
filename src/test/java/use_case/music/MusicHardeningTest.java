package use_case.music;

import entity.MusicTrack;
import interface_adapter.music.MusicController;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MusicHardeningTest {
    @Test
    void playbackDoesNotHideAPlaylistSaveFailure() throws Exception {
        MemoryPlaylist playlist = new MemoryPlaylist();
        AtomicReference<MusicOutputData> output = new AtomicReference<>();
        MusicTrack builtIn = new MusicTrack("Built-in", new URL("file:/built-in.wav"), null);
        URL imported = new URL("file:/imported.wav");
        MusicInteractor useCase = new MusicInteractor(builtIn, playlist,
                path -> new MusicTrack("Imported", imported, path), new Player(), output::set);
        send(useCase, MusicInputData.Action.LOAD);
        send(useCase, MusicInputData.Action.LOAD);
        assertEquals(2, output.get().getTracks().size());
        send(useCase, MusicInputData.Action.NEXT);
        assertTrue(output.get().isPlaying());
        assertEquals("Playing: Imported", output.get().getMessage());
        assertTrue(output.get().getStorageWarning().contains("not saved"));
        send(useCase, MusicInputData.Action.REFRESH);
        assertTrue(output.get().getStorageWarning().contains("not saved"));
        playlist.writable = true;
        send(useCase, MusicInputData.Action.PREVIOUS);
        assertEquals("", output.get().getStorageWarning());
    }

    @Test
    void aSlowMusicRequestDoesNotBlockTheSwingEventThread() throws Exception {
        CountDownLatch workerStarted = new CountDownLatch(1);
        CountDownLatch releaseWorker = new CountDownLatch(1);
        CountDownLatch swingResponded = new CountDownLatch(1);
        AtomicBoolean onSwing = new AtomicBoolean(true);
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            MusicController controller = new MusicController(input -> {
                onSwing.set(SwingUtilities.isEventDispatchThread());
                workerStarted.countDown();
                try {
                    releaseWorker.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException failure) {
                    Thread.currentThread().interrupt();
                }
            }, worker);
            SwingUtilities.invokeLater(() -> {
                controller.execute(MusicInputData.Action.ADD, -1, "slow.wav");
                SwingUtilities.invokeLater(swingResponded::countDown);
            });
            assertTrue(workerStarted.await(3, TimeUnit.SECONDS));
            assertTrue(swingResponded.await(3, TimeUnit.SECONDS));
            assertFalse(onSwing.get());
        } finally {
            releaseWorker.countDown();
            worker.shutdownNow();
        }
    }

    @Test
    void refreshTimerCannotEnqueueUnboundedWork() {
        Deque<Runnable> jobs = new ArrayDeque<>();
        AtomicInteger refreshes = new AtomicInteger();
        MusicController controller = new MusicController(input -> refreshes.incrementAndGet(), jobs::addLast);
        for (int index = 0; index < 20; index++) {
            controller.execute(MusicInputData.Action.REFRESH, -1, null);
        }
        assertEquals(1, jobs.size());
        jobs.removeFirst().run();
        controller.execute(MusicInputData.Action.REFRESH, -1, null);
        jobs.removeFirst().run();
        assertEquals(2, refreshes.get());
    }

    private static void send(MusicInteractor useCase, MusicInputData.Action command) {
        useCase.execute(new MusicInputData(command, -1, null));
    }

    private static final class MemoryPlaylist implements PlaylistStorage {
        private boolean writable;

        @Override
        public void savePlaylist(String selection, List<String> imports) throws IOException {
            if (!writable) {
                throw new IOException("read-only disk");
            }
        }

        @Override
        public List<String> loadPlaylist() {
            return List.of("BUILT_IN", "imported.wav");
        }
    }

    private static final class Player implements MusicPlayer {
        private boolean active;

        @Override
        public void play(URL source) {
            active = true;
        }

        @Override
        public void restart() {
            active = true;
        }

        @Override
        public void pause() {
            active = false;
        }

        @Override
        public void resume() {
            active = true;
        }

        @Override
        public boolean isPlaying() {
            return active;
        }

        @Override
        public boolean isAtEnd() {
            return false;
        }
    }
}
