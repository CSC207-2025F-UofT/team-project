package app;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Standalone entry using the same background audio assembly as the study room. */
public final class MusicDemo {
    private MusicDemo() {
    }

    public static void main(String[] args) {
        Path playlist = Path.of(System.getProperty("user.home"), ".lofi-playlist.txt");
        SwingUtilities.invokeLater(() -> show(playlist));
    }

    private static void show(Path playlist) {
        JFrame frame = new JFrame("Music Demo");
        MusicAssembly music = new MusicAssembly(playlist, panel -> {
            frame.setContentPane(panel);
            frame.validate();
            frame.repaint();
        }, MusicAssembly::openAudio, false);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                music.close();
            }
        });
        frame.setSize(440, 320);
        frame.setLocationRelativeTo(null);
        music.start();
        frame.setVisible(true);
    }
}
