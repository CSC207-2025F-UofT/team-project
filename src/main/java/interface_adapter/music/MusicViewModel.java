package interface_adapter.music;

import java.util.ArrayList;
import java.util.List;

/** Stores display-ready information and notifies the view when it changes. */
public class MusicViewModel {
  private List<String> tracks = new ArrayList<>();
  private int selectedIndex;
  private int loadedIndex;
  private boolean playing;
  private String message = "";
  private String storageWarning = "";
  private Runnable listener;

  public void setListener(Runnable listener) {
    this.listener = listener;
  }

  public void update(List<String> tracks, int selectedIndex, boolean playing, String message) {
    update(tracks, selectedIndex, selectedIndex, playing, message);
  }

  public void update(List<String> tracks, int selectedIndex, int loadedIndex,
                     boolean playing, String message) {
    update(tracks, selectedIndex, loadedIndex, playing, message, "");
  }

  public void update(List<String> tracks, int selectedIndex, int loadedIndex,
                     boolean playing, String message, String warning) {
    this.tracks = new ArrayList<>(tracks);
    this.selectedIndex = selectedIndex;
    this.loadedIndex = loadedIndex;
    this.playing = playing;
    this.message = message;
    this.storageWarning = warning;
    if (listener != null) {
      listener.run();
    }
  }

  public List<String> getTracks() { return new ArrayList<>(tracks); }
  public int getSelectedIndex() { return selectedIndex; }
  public int getLoadedIndex() { return loadedIndex; }
  public boolean isPlaying() { return playing; }
  public String getMessage() { return message; }

  public String displayMessage() {
    if (storageWarning.isEmpty()) {
      return message;
    }
    return message.isEmpty() ? storageWarning : message + " · " + storageWarning;
  }
}
