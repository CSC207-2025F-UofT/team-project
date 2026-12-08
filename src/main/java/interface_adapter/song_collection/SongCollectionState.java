package interface_adapter.song_collection;

import entity.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The State for the Song Collection View: the songs currently shown and a line describing them.
 */
public class SongCollectionState {

  private List<SongRow> songs = Collections.emptyList();
  private List<Song> sourceSongs = Collections.emptyList();
  private String message = "";
  private String activePlaylistId = "";
  private boolean activePlaylistEditable;

  /**
   * Creates a copy of the given state.
   *
   * @param copy the state to copy
   */
  public SongCollectionState(SongCollectionState copy) {
    songs = copy.songs;
    sourceSongs = copy.sourceSongs;
    message = copy.message;
    activePlaylistId = copy.activePlaylistId;
    activePlaylistEditable = copy.activePlaylistEditable;
  }

  /**
   * Creates an empty state: no songs and no message.
   */
  public SongCollectionState() {
  }

  /**
   * Returns the songs to display, in display order.
   *
   * @return an unmodifiable list of rows
   */
  public List<SongRow> getSongs() {
    return songs;
  }

  public void setSongs(List<SongRow> songs) {
    this.songs = Collections.unmodifiableList(new ArrayList<>(songs));
  }

  /**
   * Returns the underlying Song entities corresponding to the displayed rows.
   *
   * @return an unmodifiable list of Song entities
   */
  public List<Song> getSourceSongs() {
    return sourceSongs;
  }

  public void setSourceSongs(List<Song> sourceSongs) {
    this.sourceSongs = sourceSongs == null
            ? Collections.<Song>emptyList()
            : Collections.unmodifiableList(new ArrayList<>(sourceSongs));
  }

  /**
   * Returns the line shown above the songs, describing what they are
   * (for example a search summary or a playlist name) or explaining an error.
   *
   * @return the message, or "" if there is nothing to show
   */
  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public String getActivePlaylistId() {
    return activePlaylistId;
  }

  public void setActivePlaylistId(String activePlaylistId) {
    this.activePlaylistId = activePlaylistId == null ? "" : activePlaylistId;
    if (this.activePlaylistId.isEmpty()) {
      this.activePlaylistEditable = false;
    }
  }

  public boolean isActivePlaylistEditable() {
    return activePlaylistEditable;
  }

  public void setActivePlaylistEditable(boolean activePlaylistEditable) {
    this.activePlaylistEditable = activePlaylistEditable;
  }
}