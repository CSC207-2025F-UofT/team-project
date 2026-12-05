package interface_adapter.find_matches;

import use_case.find_matches.FindMatchesOutputBoundary;
import use_case.find_matches.FindMatchesOutputData;
import use_case.find_matches.FindMatchesOutputData.MatchData;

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

        for (MatchData match : outputData.getMatches()) {
            String row = String.format(
                    Locale.ROOT,
                    "%s — %.1f%% similarity",
                    match.userName(),
                    match.similarityPercentage()
            );

            rows.add(row);
        }

        viewModel.setError(null);
        viewModel.setRows(rows);
        viewModel.setLibraryName(
                outputData.getLibraryName());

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
