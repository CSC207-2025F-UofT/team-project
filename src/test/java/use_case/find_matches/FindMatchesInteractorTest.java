package use_case.find_matches;

import entity.Library;
import entity.Match;
import entity.QuizResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FindMatchesInteractorTest {

    private RecordingPresenter presenter;

    private static class RecordingPresenter
            implements FindMatchesOutputBoundary {

        private FindMatchesOutputData result;
        private String error;

        @Override
        public void prepareSuccessView(
                FindMatchesOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        presenter = new RecordingPresenter();
    }

    // Helper method to create sample quiz results.
    private QuizResult createResult(String name,
                                    List<Integer> answers) {
        return new QuizResult(
                name,
                LocalDate.now(),
                answers,
                Library.ROBARTS
        );
    }

    // Helper method to execute the use case with a fake DAO.
    private void execute(QuizResult current,
                         List<QuizResult> candidates) {

        FindMatchesDataAccessInterface dao = library ->
                candidates.stream()
                        .filter(result ->
                                result.getMatchedLibrary() == library)
                        .toList();

        FindMatchesInteractor interactor =
                new FindMatchesInteractor(presenter, dao);

        interactor.execute(new FindMatchesInputData(current));
    }

    @Test
    void testIdenticalAnswers() {
        QuizResult current = createResult("Current",
                List.of(0, 1, 2, 3));

        QuizResult candidate = createResult("Alex",
                List.of(0, 1, 2, 3));

        execute(current, List.of(candidate));

        assertNotNull(presenter.result);
        assertEquals(100.0,
                presenter.result.getMatches().get(0)
                        .getSimilarityPercentage(), 0.001);
    }

    @Test
    void testPartialSimilarity() {
        QuizResult current = createResult("Current",
                List.of(0, 1, 2, 3));

        QuizResult candidate = createResult("Alex",
                List.of(0, 1, 0, 0));

        execute(current, List.of(candidate));

        assertEquals(50.0,
                presenter.result.getMatches().get(0)
                        .getSimilarityPercentage(), 0.001);
    }

    @Test
    void testZeroSimilarity() {
        QuizResult current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResult candidate = createResult("Alex",
                List.of(1, 1, 1, 1));

        execute(current, List.of(candidate));

        assertEquals(0.0,
                presenter.result.getMatches().get(0)
                        .getSimilarityPercentage(), 0.001);
    }

    @Test
    void testMatchesRankedHighestFirst() {
        QuizResult current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResult alex = createResult("Alex",
                List.of(0, 0, 1, 1));

        QuizResult jamie = createResult("Jamie",
                List.of(0, 0, 0, 0));

        QuizResult sam = createResult("Sam",
                List.of(0, 1, 1, 1));

        execute(current, List.of(alex, jamie, sam));

        List<Match> matches = presenter.result.getMatches();

        assertEquals("Jamie", matches.get(0).getUserName());
        assertEquals("Alex", matches.get(1).getUserName());
        assertEquals("Sam", matches.get(2).getUserName());
    }

    @Test
    void testCurrentUserExcluded() {
        QuizResult current = createResult("Current",
                List.of(0, 1));

        QuizResult previousAttempt = createResult("current",
                List.of(0, 1));

        QuizResult candidate = createResult("Alex",
                List.of(0, 1));

        execute(current, List.of(previousAttempt, candidate));

        assertEquals(1, presenter.result.getMatches().size());
        assertEquals("Alex",
                presenter.result.getMatches().get(0).getUserName());
    }

    @Test
    void testDuplicateUsersKeepBestAttempt() {
        QuizResult current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResult attemptOne = createResult("Alex",
                List.of(0, 0, 1, 1));

        QuizResult attemptTwo = createResult("Alex",
                List.of(0, 0, 0, 0));

        execute(current, List.of(attemptOne, attemptTwo));

        assertEquals(1, presenter.result.getMatches().size());
        assertEquals(100.0,
                presenter.result.getMatches().get(0)
                        .getSimilarityPercentage(), 0.001);
    }

    @Test
    void testDifferentQuizLengthsExcluded() {
        QuizResult current = createResult("Current",
                List.of(0, 1, 2));

        QuizResult candidate = createResult("Alex",
                List.of(0, 1));

        execute(current, List.of(candidate));

        assertTrue(presenter.result.getMatches().isEmpty());
    }

    @Test
    void testDifferentLibrariesExcluded() {
        QuizResult current = new QuizResult(
                "Current", LocalDate.now(), List.of(0, 1), Library.GERSTEIN);
        QuizResult sameLibrary = new QuizResult(
                "Alex", LocalDate.now(), List.of(0, 0), Library.GERSTEIN);
        QuizResult differentLibrary = createResult("Jamie", List.of(0, 1));

        execute(current, List.of(sameLibrary, differentLibrary));

        assertEquals(Library.GERSTEIN, presenter.result.getMatchedLibrary());
        assertEquals(List.of("Alex"), presenter.result.getMatches().stream()
                .map(Match::getUserName)
                .toList());
    }

    @Test
    void testDuplicateUsernamesIgnoreCaseAndKeepBestAttempt() {
        QuizResult current = createResult("Current", List.of(0, 1, 2));
        QuizResult bestAttempt = createResult("Alex", List.of(0, 1, 3));
        QuizResult laterCandidate = createResult("aLeX", List.of(0, 3, 3));

        execute(current, List.of(bestAttempt, laterCandidate));

        List<Match> matches = presenter.result.getMatches();
        assertEquals(1, matches.size());
        assertEquals("Alex", matches.get(0).getUserName());
        assertEquals(200.0 / 3, matches.get(0).getSimilarityPercentage(), 0.001);
    }

    @Test
    void testNoMatches() {
        QuizResult current = createResult("Current",
                List.of(0, 1));

        execute(current, List.of());

        assertNotNull(presenter.result);
        assertTrue(presenter.result.getMatches().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void testInvalidQuizResult() {
        QuizResult current = createResult("Current",
                List.of());

        execute(current, List.of());

        assertNotNull(presenter.error);
        assertNull(presenter.result);
    }

    @Test
    void testNullQuizResult() {
        execute(null, List.of());

        assertNotNull(presenter.error);
        assertNull(presenter.result);
    }

    @Test
    void testDatabaseFailure() {
        FindMatchesDataAccessInterface dao = library -> {
            throw new RuntimeException("Database unavailable");
        };

        FindMatchesInteractor interactor =
                new FindMatchesInteractor(presenter, dao);

        QuizResult current = createResult("Current",
                List.of(0, 1));

        interactor.execute(new FindMatchesInputData(current));

        assertEquals("Could not retrieve matches.",
                presenter.error);
        assertNull(presenter.result);
    }

    @Test
    void testAlphabeticalTieBreaking() {
        QuizResult current = createResult("Current",
                List.of(0, 1));

        QuizResult sam = createResult("Sam", List.of(0, 1));
        QuizResult alex = createResult("Alex", List.of(0, 1));

        execute(current, List.of(sam, alex));

        assertEquals("Alex",
                presenter.result.getMatches().get(0).getUserName());
        assertEquals("Sam",
                presenter.result.getMatches().get(1).getUserName());
    }
}
