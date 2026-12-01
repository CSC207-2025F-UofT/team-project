package interface_adapter.search_tracks;

import use_case.search_tracks.SearchTracksOutputBoundary;
import use_case.search_tracks.SearchTracksOutputData;
import use_case.search_tracks.TrackOutputData;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The Presenter for the Search Tracks Use Case.
 */
public class SearchTracksPresenter implements SearchTracksOutputBoundary {

    private static final String UNKNOWN_ARTIST = "Unknown artist";

    private final SearchResultsViewModel searchResultsViewModel;

    public SearchTracksPresenter(SearchResultsViewModel searchResultsViewModel) {
        this.searchResultsViewModel = searchResultsViewModel;
    }

    @Override
    public void prepareSuccessView(SearchTracksOutputData outputData) {
        final List<SearchResultRow> rows = new ArrayList<>();
        for (TrackOutputData track : outputData.getTracks()) {
            rows.add(toRow(track));
        }

        final String message = rows.isEmpty()
                ? "No songs found for \"" + outputData.getQuery() + "\"."
                : "Top " + rows.size() + (rows.size() == 1 ? " result" : " results")
                        + " for \"" + outputData.getQuery() + "\"";

        showOnEventThread(rows, message);
    }

    @Override
    public void prepareFailView(String error) {
        showOnEventThread(Collections.<SearchResultRow>emptyList(), error);
    }

    private void showOnEventThread(List<SearchResultRow> rows, String message) {
        SwingUtilities.invokeLater(() -> {
            final SearchResultsState state = searchResultsViewModel.getState();
            state.setResults(rows);
            state.setMessage(message);
            searchResultsViewModel.notifyStateChanged();
        });
    }

    private static SearchResultRow toRow(TrackOutputData track) {
        final String artists = track.getArtistNames().isEmpty()
                ? UNKNOWN_ARTIST
                : String.join(", ", track.getArtistNames());

        return new SearchResultRow(
                track.getTitle(),
                artists,
                track.getAlbumName(),
                formatReleaseYear(track.getReleaseYear()));
    }

    /**
     * Formats a release year for display, leaving it blank when unknown (0).
     */
    static String formatReleaseYear(int releaseYear) {
        return releaseYear > 0 ? String.valueOf(releaseYear) : "";
    }
}
