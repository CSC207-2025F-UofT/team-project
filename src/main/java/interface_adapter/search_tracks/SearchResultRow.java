package interface_adapter.search_tracks;

/**
 * One display-ready row in the Search Results View.
 */
public class SearchResultRow {

  private final String title;
  private final String artists;
  private final String album;
  private final String releaseYear;

  /**
   * Creates a row.
   *
   * @param title the song title
   * @param artists the artist names, ready to display
   * @param album the album name
   * @param releaseYear the release year, or "" if unknown
   */
  public SearchResultRow(String title, String artists, String album, String releaseYear) {
    this.title = title;
    this.artists = artists;
    this.album = album;
    this.releaseYear = releaseYear;
  }

  public String getTitle() {
    return title;
  }

  public String getArtists() {
    return artists;
  }

  public String getAlbum() {
    return album;
  }

  public String getReleaseYear() {
    return releaseYear;
  }
}
