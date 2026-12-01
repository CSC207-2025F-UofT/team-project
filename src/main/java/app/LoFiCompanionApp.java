package app;

import audio.JavaSoundMusicPlayer;
import audio.WavFileAccess;
import audio.WavPlayer;
import data_access.CompanionFileStore;
import data_access.FocusSessionFileRepository;
import data_access.PlaylistFileStore;
import entity.MusicTrack;
import java.awt.BorderLayout;
import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionPresenter;
import interface_adapter.music.MusicController;
import interface_adapter.music.MusicPresenter;
import interface_adapter.music.MusicViewModel;
import interface_adapter.music.MusicVolumeControl;
import java.net.URL;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import use_case.companion.CompanionService;
import use_case.focus.FocusSessionRepository;
import use_case.focus.FocusTimerService;
import use_case.music.MusicInteractor;
import view.CompanionPanel;
import view.FocusHudPanel;
import view.MusicDock;

/** Shared application entry point, assembling the existing feature boundaries. */
public final class LoFiCompanionApp {
    private LoFiCompanionApp() {
    }

    public static FocusTimerService connectFocus(FocusSessionRepository repository,
            CompanionController controller) {
        return new FocusTimerService(repository, session -> controller.completedSession(session.getId()));
    }

    public static void main(String[] args) {
        Path home = Path.of(System.getProperty("user.home"));
        Thread loader = new Thread(() -> {
            Clip clip = null;
            try {
                CompanionService companion = new CompanionService(
                        new CompanionFileStore(home.resolve(".lofi-companion/companion.properties")),
                        bound -> ThreadLocalRandom.current().nextInt(bound));
                FocusSessionFileRepository repository = new FocusSessionFileRepository(
                        home.resolve(".lofi-companion/focus_sessions.txt"));
                URL audio = LoFiCompanionApp.class.getResource("/music/demo.wav");
                if (audio == null) {
                    throw new IllegalStateException("Built-in music is missing.");
                }
                clip = AudioSystem.getClip();
                try (AudioInputStream stream = AudioSystem.getAudioInputStream(audio)) {
                    clip.open(stream);
                }
                WavPlayer player = new WavPlayer(clip);
                SwingUtilities.invokeLater(() -> show(companion, repository, audio, player, home));
            } catch (Exception e) {
                if (clip != null) {
                    clip.close();
                }
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                        "Could not start Lo-Fi Companion: " + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE));
            }
        }, "lofi-app-loader");
        loader.start();
    }

    private static void show(CompanionService companion, FocusSessionFileRepository repository,
            URL audio, WavPlayer player, Path home) {
        CompanionPanel scene = new CompanionPanel();
        CompanionController companionController = new CompanionController(companion,
                new CompanionPresenter(scene::display));
        scene.setController(companionController);
        try {
            FocusTimerService focus = connectFocus(repository, companionController);
            FocusHudPanel hud = new FocusHudPanel(focus, 1000);
            scene.setFocusOverlay(hud, hud.getSessionsButton());

            MusicViewModel musicModel = new MusicViewModel();
            MusicPresenter musicPresenter = new MusicPresenter(musicModel);
            MusicInteractor music = new MusicInteractor(new MusicTrack("demo.wav", audio, null),
                    new PlaylistFileStore(home.resolve(".lofi-playlist.txt")),
                    new WavFileAccess(), new JavaSoundMusicPlayer(player), musicPresenter);
            MusicDock musicDock = new MusicDock(new MusicController(music), musicModel,
                    new MusicVolumeControl(player));
            scene.setMusicOverlay(musicDock);

            WeatherAssembly weather = new WeatherAssembly(home, scene);
            JPanel layout = new JPanel(new BorderLayout());
            layout.add(weather.getPanel(), BorderLayout.NORTH);
            layout.add(scene, BorderLayout.CENTER);

            JFrame frame = new JFrame("Lo-Fi Companion");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    weather.close();
                    hud.stopTimer();
                    musicDock.close();
                    companionController.close();
                }
            });
            frame.setContentPane(layout);
            frame.setSize(1100, 700);
            frame.setMinimumSize(new java.awt.Dimension(900, 640));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            companionController.initialize();
            weather.getPanel().restoreSavedCity();
        } catch (RuntimeException e) {
            player.close();
            companionController.close();
            JOptionPane.showMessageDialog(null, "Could not open Lo-Fi Companion: " + e.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
