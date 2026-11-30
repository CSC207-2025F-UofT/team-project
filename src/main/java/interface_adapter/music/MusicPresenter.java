package interface_adapter.music;

import entity.MusicTrack;
import use_case.music.MusicOutputBoundary;
import use_case.music.MusicOutputData;
import java.util.ArrayList;
import java.util.List;

/** Converts use case output into text suitable for the music view. */
public class MusicPresenter implements MusicOutputBoundary {
  private final MusicViewModel viewModel;

  public MusicPresenter(MusicViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void present(MusicOutputData output) {
    List<String> names = new ArrayList<>();
    for (MusicTrack track : output.getTracks()) {
      names.add(track.getName() + (track.isBuiltIn() ? " (Built-in Music)" : " (Imported Music)"));
    }
    viewModel.update(names, output.getSelectedIndex(), output.getLoadedIndex(),
        output.isPlaying(), output.getMessage());
  }
}
