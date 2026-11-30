package app;

import audio.WavPlayer;
import audio.JavaSoundMusicPlayer;
import audio.WavFileAccess;
import data_access.PlaylistFileStore;
import interface_adapter.music.MusicController;
import interface_adapter.music.MusicPresenter;
import interface_adapter.music.MusicViewModel;
import use_case.music.MusicInteractor;
import use_case.music.PlaylistStorage;
import view.MusicPanel;

import java.net.URL;
import java.nio.file.Path;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import entity.MusicTrack;

public class MusicDemo {
  public static void main(String[] args) throws Exception {
    // 从运行时的资源根目录查找随程序打包的 WAV。
    URL audio = MusicDemo.class.getResource("/music/demo.wav");
    if (audio == null) {
      throw new IllegalStateException("Cannot find /music/demo.wav");
    }

    // Clip 会预加载音频，因此加载完毕后可以关闭输入流。
    Clip clip = AudioSystem.getClip();
    try (AudioInputStream input = AudioSystem.getAudioInputStream(audio)) {
      clip.open(input);
    }

    // 在 Swing 的事件派发线程（EDT）上创建并显示窗口。
    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("Music Demo");
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      // 曲目名称用于显示，audio 指向内置 WAV，true 表示它来自应用资源。
      MusicTrack builtInTrack = new MusicTrack("demo.wav", audio, null);
      // 使用用户目录保存歌单，让应用重新启动后可以读取同一个文件。
      Path playlistFile = Path.of(System.getProperty("user.home"), ".lofi-playlist.txt");
      PlaylistStorage storage = new PlaylistFileStore(playlistFile);
      MusicViewModel viewModel = new MusicViewModel();
      MusicPresenter presenter = new MusicPresenter(viewModel);
      MusicInteractor interactor = new MusicInteractor(builtInTrack, storage,
          new WavFileAccess(), new JavaSoundMusicPlayer(new WavPlayer(clip)), presenter);
      frame.add(new MusicPanel(new MusicController(interactor), viewModel));
      frame.setSize(440, 320);
      frame.setLocationRelativeTo(null);
      frame.setVisible(true);
    });
  }
}
