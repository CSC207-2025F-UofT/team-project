package data_access;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlaylistFileStoreTest {

  @Test
  public void missingPlaylistUsesBuiltInTrack() throws IOException {
    // Create a temporary file and remove it to simulate a first launch.
    Path testFile = Files.createTempFile("playlist-missing-", ".txt");
    Files.delete(testFile);

    PlaylistFileStore store = new PlaylistFileStore(testFile);

    // A missing playlist should select the built-in track by default.
    assertEquals(List.of("BUILT_IN"), store.loadPlaylist());
  }

  @Test
  public void emptyPlaylistUsesBuiltInTrack() throws IOException {
    // Use a separate empty file instead of the user's real playlist.
    Path testFile = Files.createTempFile("playlist-empty-", ".txt");

    try {
      PlaylistFileStore store = new PlaylistFileStore(testFile);

      // An empty playlist should also select the built-in track.
      assertEquals(List.of("BUILT_IN"), store.loadPlaylist());
    } finally {
      Files.deleteIfExists(testFile);
    }
  }

  @Test
  public void savesAndRestoresPlaylist() throws IOException {
    Path testFile = Files.createTempFile("playlist-save-", ".txt");

    try {
      PlaylistFileStore store = new PlaylistFileStore(testFile);

      // The first saved value identifies the selected track.
      String selectedTrack = "D:/Music/demo2.wav";
      List<String> paths = List.of(
          "D:/Music/demo1.wav",
          "D:/Music/demo2.wav"
      );

      store.savePlaylist(selectedTrack, paths);

      // The selected track is first, followed by the imported paths.
      List<String> expected = List.of(
          "D:/Music/demo2.wav",
          "D:/Music/demo1.wav",
          "D:/Music/demo2.wav"
      );

      assertEquals(expected, store.loadPlaylist());
    } finally {
      Files.deleteIfExists(testFile);
    }
  }

  @Test
  public void savesAndRestoresChinesePath() throws IOException {
    Path testFile = Files.createTempFile("playlist-chinese-", ".txt");

    try {
      PlaylistFileStore store = new PlaylistFileStore(testFile);

      // Check that a path containing Chinese characters is preserved.
      String musicPath = "D:/音乐/我的歌曲.wav";

      store.savePlaylist(musicPath, List.of(musicPath));

      assertEquals(
          List.of(musicPath, musicPath),
          store.loadPlaylist()
      );
    } finally {
      Files.deleteIfExists(testFile);
    }
  }
}
