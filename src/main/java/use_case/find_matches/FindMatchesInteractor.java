package use_case.find_matches;

import entity.Library;
import entity.Match;
import entity.QuizResult;
import use_case.QuizResultData;
import use_case.find_matches.FindMatchesOutputData.MatchData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FindMatchesInteractor implements FindMatchesInputBoundary {

    private final FindMatchesOutputBoundary presenter;
    private final FindMatchesDataAccessInterface dao;

    public FindMatchesInteractor(FindMatchesOutputBoundary presenter,
                                 FindMatchesDataAccessInterface dao) {
        this.presenter = presenter;
        this.dao = dao;
    }

    @Override
    public void execute(FindMatchesInputData inputData) {
        QuizResultData current = inputData == null ? null : inputData.getCurrentResult();
        if (current == null || current.chosenIndices().isEmpty() || current.libraryId() == null) {
            presenter.prepareFailView("No valid quiz result found.");
            return;
        }

        Library library;
        try {
            library = Library.valueOf(current.libraryId());
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("No valid quiz result found.");
            return;
        }

        QuizResult currentResult = toEntity(current, library);
        List<QuizResultData> candidates;

        try {
            candidates = dao.findByLibrary(current.libraryId());
        } catch (RuntimeException e) {
            presenter.prepareFailView("Could not retrieve matches.");
            return;
        }

        Map<String, Match> bestMatches = new HashMap<>();

        for (QuizResultData candidateData : candidates) {
            QuizResult candidate = toEntity(candidateData, library);

            // Exclude the current user.
            if (candidate.getUserName().equalsIgnoreCase(
                    currentResult.getUserName())) {
                continue;
            }

            // Exclude results with different numbers of questions.
            if (candidate.getChosenIndices().size() !=
                    currentResult.getChosenIndices().size()) {
                continue;
            }

            double similarity = calculateSimilarity(
                    currentResult, candidate);

            Match match = new Match(candidate, similarity);

            // Keep only the best result for each user.
            String username = candidate.getUserName()
                    .toLowerCase(java.util.Locale.ROOT);

            Match existing = bestMatches.get(username);

            if (existing == null ||
                    similarity > existing.getSimilarityPercentage()) {
                bestMatches.put(username, match);
            }
        }

        // Rank matches from highest to lowest similarity.
        List<Match> matches = new ArrayList<>(bestMatches.values());

        matches.sort(
                Comparator.comparingDouble(
                                Match::getSimilarityPercentage)
                        .reversed()
                        .thenComparing(Match::getUserName)
        );

        List<MatchData> outputMatches = matches.stream()
                .map(match -> new MatchData(match.getUserName(), match.getSimilarityPercentage()))
                .toList();
        presenter.prepareSuccessView(
                new FindMatchesOutputData(outputMatches, library.getDisplayName()));
    }

    private QuizResult toEntity(QuizResultData data, Library library) {
        return new QuizResult(data.userName(), data.dateTaken(), data.chosenIndices(), library);
    }

    private double calculateSimilarity(QuizResult first,
                                       QuizResult second) {
        int matchingAnswers = first.similarityTo(second);
        int totalQuestions = first.getChosenIndices().size();

        return 100.0 * matchingAnswers / totalQuestions;
    }
}
