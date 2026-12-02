package use_case.find_matches;

import entity.Match;
import entity.QuizResult;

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
        QuizResult currentResult = inputData.getCurrentResult();

        if (currentResult == null ||
                currentResult.getChosenIndices().isEmpty()) {
            presenter.prepareFailView("No valid quiz result found.");
            return;
        }

        List<QuizResult> candidates;

        try {
            candidates = dao.findByLibrary(
                    currentResult.getMatchedLibrary());
        } catch (RuntimeException e) {
            presenter.prepareFailView("Could not retrieve matches.");
            return;
        }

        Map<String, Match> bestMatches = new HashMap<>();

        for (QuizResult candidate : candidates) {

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

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        matches, currentResult.getMatchedLibrary()));
    }

    private double calculateSimilarity(QuizResult first,
                                       QuizResult second) {
        int matchingAnswers = first.similarityTo(second);
        int totalQuestions = first.getChosenIndices().size();

        return 100.0 * matchingAnswers / totalQuestions;
    }
}
