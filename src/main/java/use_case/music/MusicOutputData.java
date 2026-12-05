package use_case.music;

import entity.MusicTrack;
import java.util.ArrayList;
import java.util.List;

/** A snapshot of the playlist and playback status for the presenter. */
public class MusicOutputData {
  private final List<MusicTrack> tracks;
  private final int selectedIndex;
  private final int loadedIndex;
  private final boolean playing;
  private final String message;
  private final String storageWarning;

  public MusicOutputData(List<MusicTrack> tracks,
                         int selectedIndex,
                         boolean playing,
                         String message) {
    this(tracks, selectedIndex, selectedIndex, playing, message);
  }

  public MusicOutputData(List<MusicTrack> tracks,
                         int selectedIndex, int loadedIndex,
                         boolean playing,
                         String message) {
    this(tracks, selectedIndex, loadedIndex, playing, message, "");
  }

  public MusicOutputData(List<MusicTrack> tracks,
                         int selectedIndex,
                         int loadedIndex,
                         boolean playing,
                         String message,
                         String storageWarning) {
    this.tracks = new ArrayList<>(tracks);
    this.selectedIndex = selectedIndex;
    this.loadedIndex = loadedIndex;
    this.playing = playing;
    this.message = message;
    this.storageWarning = storageWarning;
  }

  public List<MusicTrack> getTracks() {
    return new ArrayList<>(tracks);
  }

  public int getSelectedIndex() {
    return selectedIndex;
  }

  public int getLoadedIndex() { return loadedIndex; }

  public boolean isPlaying() {
    return playing;
  }

  public String getStorageWarning() {
    return storageWarning;
  }

  public String getMessage() {
    return message;
  }
}
