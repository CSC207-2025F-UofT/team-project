package entity;

import java.net.URL;

/** The information needed to identify a track in the playlist. */
public class MusicTrack {
  private final String name;
  private final URL source;
  private final String path;

  public MusicTrack(String name, URL source, String path) {
    this.name = name;
    this.source = source;
    this.path = path;
  }

  public String getName() {
    return name;
  }

  public URL getSource() {
    return source;
  }

  /** A null path identifies a bundled track rather than an imported file. */
  public String getPath() {
    return path;
  }

  public boolean isBuiltIn() {
    return path == null;
  }
}
