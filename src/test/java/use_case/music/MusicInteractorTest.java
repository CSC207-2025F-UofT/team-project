package use_case.music;

import entity.MusicTrack;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MusicInteractorTest {
  private static class Storage implements PlaylistStorage {
    List<String> lines = new ArrayList<>(List.of("BUILT_IN"));
    boolean failLoad;
    int saves;

    public void savePlaylist(String selection, List<String> paths) {
      saves++;
      lines = new ArrayList<>();
      lines.add(selection);
      lines.addAll(paths);
    }
    public List<String> loadPlaylist() throws IOException {
      if (failLoad) {
        throw new IOException("unavailable");
      }
      return new ArrayList<>(lines);
    }
  }

  private static class Player implements MusicPlayer {
    boolean playing;
    int newTracks;
    public void play(URL source) {
      newTracks++;
      playing = true;
    }
    public void restart() { playing = true; }
    public void pause() { playing = false; }
    public void resume() { playing = true; }
    public boolean isPlaying() { return playing; }
    public boolean isAtEnd() { return false; }
  }

  private static class Output implements MusicOutputBoundary {
    MusicOutputData last;
    public void present(MusicOutputData data) { last = data; }
  }

  private static class Files implements MusicFileAccess {
    public MusicTrack read(String path) throws IOException {
      if (path.equals("missing")) {
        throw new IOException("missing");
      }
      return new MusicTrack(path, new URL("file:/" + path), path);
    }
  }

  private static void send(MusicInteractor interactor, MusicInputData.Action action,
                           int index, String path) {
    interactor.execute(new MusicInputData(action, index, path));
  }

  @Test
  void addSelectAndRestorePlaylist() throws Exception {
    Storage storage = new Storage();
    Player player = new Player();
    Output output = new Output();
    MusicTrack builtIn = new MusicTrack("demo.wav", new URL("file:/demo.wav"), null);
    MusicInteractor first = new MusicInteractor(builtIn, storage, new Files(), player, output);
    send(first, MusicInputData.Action.LOAD, -1, null);
    send(first, MusicInputData.Action.ADD, -1, "song.wav");
    assertEquals(List.of("song.wav", "song.wav"), storage.lines);
    assertEquals(1, output.last.getSelectedIndex());

    MusicInteractor reopened = new MusicInteractor(builtIn, storage, new Files(), player, output);
    send(reopened, MusicInputData.Action.LOAD, -1, null);
    assertEquals(2, output.last.getTracks().size());
    assertEquals(1, output.last.getSelectedIndex());
  }

  @Test
  void missingFilesAreRetainedWhenSaving() throws Exception {
    Storage storage = new Storage();
    storage.lines = new ArrayList<>(List.of("missing", "missing"));
    Output output = new Output();
    MusicInteractor interactor = new MusicInteractor(
        new MusicTrack("demo.wav", new URL("file:/demo.wav"), null),
        storage, new Files(), new Player(), output);
    send(interactor, MusicInputData.Action.LOAD, -1, null);
    assertEquals(1, output.last.getTracks().size());
    assertTrue(output.last.getMessage().contains("could not be found"));
    send(interactor, MusicInputData.Action.ADD, -1, "song.wav");
    assertEquals(List.of("song.wav", "missing", "song.wav"), storage.lines);
  }

  @Test
  void failedLoadDoesNotOverwriteStoredPlaylist() throws Exception {
    Storage storage = new Storage();
    storage.failLoad = true;
    MusicInteractor interactor = new MusicInteractor(
        new MusicTrack("demo.wav", new URL("file:/demo.wav"), null),
        storage, new Files(), new Player(), new Output());
    send(interactor, MusicInputData.Action.LOAD, -1, null);
    send(interactor, MusicInputData.Action.ADD, -1, "song.wav");
    assertEquals(0, storage.saves);
  }

  @Test
  void playbackAndNavigationUseSelectedTrack() throws Exception {
    Storage storage = new Storage();
    Player player = new Player();
    Output output = new Output();
    MusicInteractor interactor = new MusicInteractor(
        new MusicTrack("demo.wav", new URL("file:/demo.wav"), null),
        storage, new Files(), player, output);
    send(interactor, MusicInputData.Action.LOAD, -1, null);
    send(interactor, MusicInputData.Action.ADD, -1, "song.wav");
    send(interactor, MusicInputData.Action.PLAY_PAUSE, -1, null);
    assertTrue(output.last.isPlaying());
    assertEquals(1, player.newTracks);
    send(interactor, MusicInputData.Action.PLAY_PAUSE, -1, null);
    assertFalse(output.last.isPlaying());
    send(interactor, MusicInputData.Action.PREVIOUS, -1, null);
    assertEquals(0, output.last.getSelectedIndex());
    assertTrue(output.last.isPlaying());
    assertEquals(2, player.newTracks);
  }

  @Test
  void realFilesAndStorageRestoreImportedTrack() throws Exception {
    java.nio.file.Path playlist = java.nio.file.Files.createTempFile("music-integration-", ".txt");
    try {
      java.net.URL resource = getClass().getResource("/music/test-tone.wav");
      assertNotNull(resource);
      String path = new java.io.File(resource.toURI()).getAbsolutePath();
      MusicTrack builtIn = new MusicTrack("demo.wav", new URL("file:/demo.wav"), null);
      Output output = new Output();
      PlaylistStorage storage = new data_access.PlaylistFileStore(playlist);
      MusicInteractor first = new MusicInteractor(builtIn, storage,
          new audio.WavFileAccess(), new Player(), output);
      send(first, MusicInputData.Action.LOAD, -1, null);
      send(first, MusicInputData.Action.ADD, -1, path);
      assertEquals(2, output.last.getTracks().size());
      MusicInteractor reopened = new MusicInteractor(builtIn, storage,
          new audio.WavFileAccess(), new Player(), output);
      send(reopened, MusicInputData.Action.LOAD, -1, null);
      assertEquals(2, output.last.getTracks().size());
      assertEquals(1, output.last.getSelectedIndex());
      assertEquals(path, output.last.getTracks().get(1).getPath());
    } finally {
      java.nio.file.Files.deleteIfExists(playlist);
    }
  }
}
