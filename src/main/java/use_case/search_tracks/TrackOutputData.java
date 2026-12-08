package use_case.search_tracks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Data about a single track that the Search Tracks Use Case hands to the presenter,
 * so that entities do not cross the output boundary.
 */
public class TrackOutputData {

  private final String spotifyId;
  private final String title;
  private final List<String> artistNames;
  private final List<String> artistIds;
  private final String albumName;
  private final List<String> genres;
  private final int releaseYear;
  private final String isrc;

  /**
   * Creates display-only data for one track.
   *
   * @param title the title of the track
   * @param artistNames the names of the artists who performed the track
   * @param albumName the name of the album the track appears on
   * @param releaseYear the year the track was released, or 0 if unknown
   */
  public TrackOutputData(String title,
                         List<String> artistNames,
                         String albumName,
                         int releaseYear) {
    this("", title, artistNames, Collections.<String>emptyList(),
            albumName, Collections.<String>emptyList(), releaseYear, "");
  }

  /**
   * Creates full output data for one track, including metadata needed by downstream features.
   *
   * @param spotifyId the Spotify track ID
   * @param title the title of the track
   * @param artistNames the names of the artists who performed the track
   * @param artistIds the Spotify artist IDs
   * @param albumName the name of the album the track appears on
   * @param genres the track or artist genres
   * @param releaseYear the year the track was released, or 0 if unknown
   * @param isrc the ISRC code, or "" if unavailable
   */
  public TrackOutputData(String spotifyId,
                         String title,
                         List<String> artistNames,
                         List<String> artistIds,
                         String albumName,
                         List<String> genres,
                         int releaseYear,
                         String isrc) {
    this.spotifyId = spotifyId == null ? "" : spotifyId;
    this.title = title;
    this.artistNames = Collections.unmodifiableList(new ArrayList<>(artistNames));
    this.artistIds = artistIds == null
            ? Collections.<String>emptyList()
            : Collections.unmodifiableList(new ArrayList<>(artistIds));
    this.albumName = albumName;
    this.genres = genres == null
            ? Collections.<String>emptyList()
            : Collections.unmodifiableList(new ArrayList<>(genres));
    this.releaseYear = releaseYear;
    this.isrc = isrc == null ? "" : isrc;
  }

  public String getSpotifyId() {
    return spotifyId;
  }

  public String getTitle() {
    return title;
  }

  public List<String> getArtistNames() {
    return artistNames;
  }

  public List<String> getArtistIds() {
    return artistIds;
  }

  public String getAlbumName() {
    return albumName;
  }

  public List<String> getGenres() {
    return genres;
  }

  /**
   * Returns the year the track was released.
   *
   * @return the release year, or 0 if unknown
   */
  public int getReleaseYear() {
    return releaseYear;
  }

  public String getIsrc() {
    return isrc;
  }
}