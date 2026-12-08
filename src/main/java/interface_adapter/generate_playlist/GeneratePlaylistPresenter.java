package interface_adapter.generate_playlist;

import entity.Song;
import java.util.ArrayList;
import java.util.List;
import use_case.generate_playlist.GeneratePlaylistOutputBoundary;
import use_case.generate_playlist.GeneratePlaylistOutputData;
import use_case.generate_playlist.RecommendedSong;

/**
 * Presenter that formats {@link GeneratePlaylistOutputData} into table rows and
 * updates {@link GeneratePlaylistViewModel}.
 */
public class GeneratePlaylistPresenter implements GeneratePlaylistOutputBoundary {

    private final GeneratePlaylistViewModel viewModel;

    public GeneratePlaylistPresenter(GeneratePlaylistViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(GeneratePlaylistOutputData outputData) {
        final List<GeneratePlaylistRow> rows = new ArrayList<>();
        for (RecommendedSong rec : outputData.getRecommendations()) {
            final Song song = rec.getSong();
            rows.add(new GeneratePlaylistRow(
                    song.getTitle(),
                    song.getArtistsDisplay(),
                    song.getAlbum(),
                    song.getReleaseYear(),
                    rec.getMatchPercentage(),
                    rec.getExplanation()
            ));
        }

        final GeneratePlaylistState state = viewModel.getState();
        state.setPlaylistName(outputData.getPlaylist().getName());
        state.setGenreFilter(outputData.getAppliedGenreFilter());
        state.setArtistFilter(outputData.getAppliedArtistFilter());
        state.setRows(rows);
        state.setErrorMessage("");
        state.setStatusMessage(
                "Generated \"" + outputData.getPlaylist().getName()
                        + "\" (" + rows.size() + " tracks saved).");

        viewModel.setState(state);
        viewModel.fireStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final GeneratePlaylistState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        state.setStatusMessage("");
        viewModel.setState(state);
        viewModel.fireStateChanged();
    }
}