package interface_adapter.find_matches;

import entity.Match;
import use_case.find_matches.FindMatchesOutputBoundary;
import use_case.find_matches.FindMatchesOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FindMatchesPresenter
        implements FindMatchesOutputBoundary {

    private final FindMatchesViewModel viewModel;

    public FindMatchesPresenter(
            FindMatchesViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            FindMatchesOutputData outputData) {

        List<String> rows = new ArrayList<>();

        for (Match match : outputData.getMatches()) {
            String row = String.format(
                    Locale.ROOT,
                    "%s — %.1f%% similarity",
                    match.getUserName(),
                    match.getSimilarityPercentage()
            );

            rows.add(row);
        }

        viewModel.setError(null);
        viewModel.setRows(rows);
        viewModel.setLibraryName(
                outputData.getMatchedLibrary().getDisplayName());

        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setError(errorMessage);
        viewModel.setRows(List.of());
        viewModel.setLibraryName(null);
        viewModel.firePropertyChanged();
    }
}
