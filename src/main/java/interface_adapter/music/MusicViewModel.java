package interface_adapter.music;

import java.util.ArrayList;
import java.util.List;

/** Stores display-ready information and notifies the view when it changes. */
public class MusicViewModel {
  private List<String> tracks = new ArrayList<>();
  private int selectedIndex;
  private boolean playing;
  private String message = "";
  private Runnable listener;

  public void setListener(Runnable listener) {
    this.listener = listener;
  }

  public void update(List<String> tracks, int selectedIndex, boolean playing, String message) {
    this.tracks = new ArrayList<>(tracks);
    this.selectedIndex = selectedIndex;
    this.playing = playing;
    this.message = message;
    if (listener != null) {
      listener.run();
    }
  }

  public List<String> getTracks() { return new ArrayList<>(tracks); }
  public int getSelectedIndex() { return selectedIndex; }
  public boolean isPlaying() { return playing; }
  public String getMessage() { return message; }
}
