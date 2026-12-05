package use_case.music;

import entity.MusicTrack;
import java.io.IOException;

/** Converts an imported file path into a playable track. */
public interface MusicFileAccess {
  MusicTrack read(String path) throws IOException;
}
