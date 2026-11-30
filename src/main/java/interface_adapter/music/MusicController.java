package interface_adapter.music;

import use_case.music.MusicInputBoundary;
import use_case.music.MusicInputData;

/** Converts user actions into requests for the use case. */
public class MusicController {
  private final MusicInputBoundary interactor;

  public MusicController(MusicInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(MusicInputData.Action action, int index, String path) {
    interactor.execute(new MusicInputData(action, index, path));
  }
}
