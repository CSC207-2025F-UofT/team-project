package use_case.music;

import java.io.IOException;
import java.net.URL;

/** The operations the music use case needs from an audio player. */
public interface MusicPlayer {
  void play(URL source) throws IOException;

  void restart();

  void pause();

  void resume();

  boolean isPlaying();

  boolean isAtEnd();
}
