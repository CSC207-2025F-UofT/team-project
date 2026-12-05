package interface_adapter.music;

import entity.MusicTrack;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import use_case.music.MusicOutputBoundary;
import use_case.music.MusicOutputData;

/** Converts playback and storage feedback into display text on the injected UI executor. */
public class MusicPresenter implements MusicOutputBoundary {
    private final MusicViewModel viewModel;
    private final Executor ui;

    public MusicPresenter(MusicViewModel viewModel) {
        this(viewModel, Runnable::run);
    }

    public MusicPresenter(MusicViewModel viewModel, Executor ui) {
        this.viewModel = viewModel;
        this.ui = ui;
    }

    @Override
    public void present(MusicOutputData output) {
        List<String> names = new ArrayList<>();
        for (MusicTrack track : output.getTracks()) {
            names.add(track.getName() + (track.isBuiltIn() ? " (Built-in Music)" : " (Imported Music)"));
        }
        ui.execute(() -> viewModel.update(names, output.getSelectedIndex(), output.getLoadedIndex(),
                output.isPlaying(), output.getMessage(), output.getStorageWarning()));
    }
}
