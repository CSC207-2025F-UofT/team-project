package use_case.music;

/** Entry point for requests from the music controller. */
public interface MusicInputBoundary {
  void execute(MusicInputData input);
}
