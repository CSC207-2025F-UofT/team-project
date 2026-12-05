package app;

import audio.JavaSoundMusicPlayer;
import audio.WavFileAccess;
import audio.WavPlayer;
import data_access.PlaylistFileStore;
import entity.MusicTrack;
import interface_adapter.music.MusicController;
import interface_adapter.music.MusicPresenter;
import interface_adapter.music.MusicViewModel;
import interface_adapter.music.MusicVolumeControl;
import java.awt.BorderLayout;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import use_case.music.MusicInteractor;
import view.MusicDock;
import view.MusicPanel;

/** Optional audio area. The single worker owns the clip and all music/file operations. */
final class MusicAssembly implements AutoCloseable {
    @FunctionalInterface
    interface AudioLoader {
        WavPlayer open(URL source) throws IOException, LineUnavailableException, UnsupportedAudioFileException;
    }

    private final ExecutorService worker = Executors.newSingleThreadExecutor(
            action -> new Thread(action, "lofi-music"));
    private final Path playlist;
    private final Consumer<JPanel> showPanel;
    private final AudioLoader audioLoader;
    private final boolean compact;
    private WavPlayer player;
    private boolean closed;
    private Runnable closePanel = () -> { };

    MusicAssembly(Path playlist, Consumer<JPanel> showPanel, AudioLoader audioLoader, boolean compact) {
        this.playlist = playlist;
        this.showPanel = showPanel;
        this.audioLoader = audioLoader;
        this.compact = compact;
    }

    void start() {
        showPanel.accept(message("music-loading", "Loading music…"));
        worker.execute(this::load);
    }

    private void load() {
        try {
            URL source = MusicAssembly.class.getResource("/music/demo.wav");
            if (source == null) {
                throw new IOException("Built-in WAV is missing.");
            }
            List<MusicTrack> tracks = List.of(
                    new MusicTrack("demo.wav", source, null),
                    bundledTrack("Rain.wav"),
                    bundledTrack("Study.wav"));
            WavPlayer opened = audioLoader.open(source);
            player = opened;
            SwingUtilities.invokeLater(() -> install(tracks, opened));
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException
                | IllegalArgumentException | SecurityException failure) {
            SwingUtilities.invokeLater(() -> {
                if (!closed) {
                    showPanel.accept(message("music-unavailable", "Music unavailable; other tools are still available."));
                }
            });
        }
    }

    private static MusicTrack bundledTrack(String name) throws IOException {
        URL source = MusicAssembly.class.getResource("/music/" + name);
        if (source == null) {
            throw new IOException("Built-in WAV is missing: " + name);
        }
        return new MusicTrack(name, source, null);
    }

    private void install(List<MusicTrack> tracks, WavPlayer opened) {
        if (closed) {
            return;
        }
        MusicViewModel model = new MusicViewModel();
        MusicPresenter presenter = new MusicPresenter(model, SwingUtilities::invokeLater);
        MusicInteractor interactor = new MusicInteractor(tracks,
                new PlaylistFileStore(playlist), new WavFileAccess(), new JavaSoundMusicPlayer(opened), presenter);
        MusicController controller = new MusicController(interactor, worker);
        if (compact) {
            MusicVolumeControl volume = new MusicVolumeControl(opened, worker, SwingUtilities::invokeLater);
            MusicDock panel = new MusicDock(controller, model, volume);
            closePanel = panel::close;
            showPanel.accept(panel);
        } else {
            MusicPanel panel = new MusicPanel(controller, model);
            closePanel = panel::close;
            showPanel.accept(panel);
        }
    }

    private static JPanel message(String name, String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setName(name);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        panel.add(new JLabel(text), BorderLayout.CENTER);
        return panel;
    }

    static WavPlayer openAudio(URL source)
            throws IOException, LineUnavailableException, UnsupportedAudioFileException {
        Clip clip = AudioSystem.getClip();
        try (AudioInputStream input = AudioSystem.getAudioInputStream(source)) {
            clip.open(input);
            return new WavPlayer(clip);
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException | RuntimeException failure) {
            clip.close();
            throw failure;
        }
    }

    @Override
    public void close() {
        if (!closed) {
            closed = true;
            closePanel.run();
            worker.execute(() -> {
                if (player != null) {
                    player.close();
                }
            });
            worker.shutdown();
        }
    }
}
