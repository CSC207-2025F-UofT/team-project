package use_case.music;

import entity.MusicTrack;
import java.util.ArrayList;
import java.util.List;

/** A snapshot of the playlist and playback status for the presenter. */
public class MusicOutputData {
  private final List<MusicTrack> tracks;
  private final int selectedIndex;
  private final boolean playing;
  private final String message;

  public MusicOutputData(List<MusicTrack> tracks, int selectedIndex,
                         boolean playing, String message) {
    this.tracks = new ArrayList<>(tracks);
    this.selectedIndex = selectedIndex;
    this.playing = playing;
    this.message = message;
  }

  public List<MusicTrack> getTracks() {
    return new ArrayList<>(tracks);
  }

  public int getSelectedIndex() {
    return selectedIndex;
  }

  public boolean isPlaying() {
    return playing;
  }

  public String getMessage() {
    return message;
  }
}
