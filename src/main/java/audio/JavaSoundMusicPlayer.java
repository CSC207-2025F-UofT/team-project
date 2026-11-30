package audio;

import use_case.music.MusicPlayer;

import java.io.IOException;
import java.net.URL;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Adapts the Java Sound player to the interface used by the music use case. */
public class JavaSoundMusicPlayer implements MusicPlayer {
  private final WavPlayer player;

  public JavaSoundMusicPlayer(WavPlayer player) {
    this.player = player;
  }

  @Override
  public void play(URL source) throws IOException {
    try {
      player.play(source);
    } catch (UnsupportedAudioFileException | LineUnavailableException
             | IllegalArgumentException e) {
      throw new IOException("Could not open audio", e);
    }
  }

  @Override
  public void restart() {
    player.play();
  }

  @Override
  public void pause() {
    player.pause();
  }

  @Override
  public void resume() {
    player.resume();
  }

  @Override
  public boolean isPlaying() {
    return player.isPlaying();
  }

  @Override
  public boolean isAtEnd() {
    return player.isAtEnd();
  }
}
