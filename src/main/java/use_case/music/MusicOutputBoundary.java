package use_case.music;

/** Receives the result of a music request. */
public interface MusicOutputBoundary {
  void present(MusicOutputData output);
}
