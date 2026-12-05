package use_case.find_matches;

import entity.Library;
import use_case.QuizResultData;
import use_case.find_matches.FindMatchesOutputData.MatchData;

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
    private QuizResultData createResult(String name,
                                        List<Integer> answers) {
        return new QuizResultData(
                name,
                LocalDate.now(),
                answers,
                Library.ROBARTS.name()
        );
    }

    // Helper method to execute the use case with a fake DAO.
    private void execute(QuizResultData current,
                         List<QuizResultData> candidates) {

        FindMatchesDataAccessInterface dao = library ->
                candidates.stream()
                        .filter(result ->
                                result.libraryId().equals(library))
                        .toList();

        FindMatchesInteractor interactor =
                new FindMatchesInteractor(presenter, dao);

        interactor.execute(new FindMatchesInputData(current));
    }

    @Test
    void testIdenticalAnswers() {
        QuizResultData current = createResult("Current",
                List.of(0, 1, 2, 3));

        QuizResultData candidate = createResult("Alex",
                List.of(0, 1, 2, 3));

        execute(current, List.of(candidate));

        assertNotNull(presenter.result);
        assertEquals(100.0,
                presenter.result.getMatches().get(0)
                        .similarityPercentage(), 0.001);
    }

    @Test
    void testPartialSimilarity() {
        QuizResultData current = createResult("Current",
                List.of(0, 1, 2, 3));

        QuizResultData candidate = createResult("Alex",
                List.of(0, 1, 0, 0));

        execute(current, List.of(candidate));

        assertEquals(50.0,
                presenter.result.getMatches().get(0)
                        .similarityPercentage(), 0.001);
    }

    @Test
    void testZeroSimilarity() {
        QuizResultData current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResultData candidate = createResult("Alex",
                List.of(1, 1, 1, 1));

        execute(current, List.of(candidate));

        assertEquals(0.0,
                presenter.result.getMatches().get(0)
                        .similarityPercentage(), 0.001);
    }

    @Test
    void testMatchesRankedHighestFirst() {
        QuizResultData current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResultData alex = createResult("Alex",
                List.of(0, 0, 1, 1));

        QuizResultData jamie = createResult("Jamie",
                List.of(0, 0, 0, 0));

        QuizResultData sam = createResult("Sam",
                List.of(0, 1, 1, 1));

        execute(current, List.of(alex, jamie, sam));

        List<MatchData> matches = presenter.result.getMatches();

        assertEquals("Jamie", matches.get(0).userName());
        assertEquals("Alex", matches.get(1).userName());
        assertEquals("Sam", matches.get(2).userName());
    }

    @Test
    void testCurrentUserExcluded() {
        QuizResultData current = createResult("Current",
                List.of(0, 1));

        QuizResultData previousAttempt = createResult("current",
                List.of(0, 1));

        QuizResultData candidate = createResult("Alex",
                List.of(0, 1));

        execute(current, List.of(previousAttempt, candidate));

        assertEquals(1, presenter.result.getMatches().size());
        assertEquals("Alex",
                presenter.result.getMatches().get(0).userName());
    }

    @Test
    void testDuplicateUsersKeepBestAttempt() {
        QuizResultData current = createResult("Current",
                List.of(0, 0, 0, 0));

        QuizResultData attemptOne = createResult("Alex",
                List.of(0, 0, 1, 1));

        QuizResultData attemptTwo = createResult("Alex",
                List.of(0, 0, 0, 0));

        execute(current, List.of(attemptOne, attemptTwo));

        assertEquals(1, presenter.result.getMatches().size());
        assertEquals(100.0,
                presenter.result.getMatches().get(0)
                        .similarityPercentage(), 0.001);
    }

    @Test
    void testDifferentQuizLengthsExcluded() {
        QuizResultData current = createResult("Current",
                List.of(0, 1, 2));

        QuizResultData candidate = createResult("Alex",
                List.of(0, 1));

        execute(current, List.of(candidate));

        assertTrue(presenter.result.getMatches().isEmpty());
    }

    @Test
    void testDifferentLibrariesExcluded() {
        QuizResultData current = new QuizResultData(
                "Current", LocalDate.now(), List.of(0, 1), Library.GERSTEIN.name());
        QuizResultData sameLibrary = new QuizResultData(
                "Alex", LocalDate.now(), List.of(0, 0), Library.GERSTEIN.name());
        QuizResultData differentLibrary = createResult("Jamie", List.of(0, 1));

        execute(current, List.of(sameLibrary, differentLibrary));

        assertEquals(Library.GERSTEIN.getDisplayName(), presenter.result.getLibraryName());
        assertEquals(List.of("Alex"), presenter.result.getMatches().stream()
                .map(MatchData::userName)
                .toList());
    }

    @Test
    void testDuplicateUsernamesIgnoreCaseAndKeepBestAttempt() {
        QuizResultData current = createResult("Current", List.of(0, 1, 2));
        QuizResultData bestAttempt = createResult("Alex", List.of(0, 1, 3));
        QuizResultData laterCandidate = createResult("aLeX", List.of(0, 3, 3));

        execute(current, List.of(bestAttempt, laterCandidate));

        List<MatchData> matches = presenter.result.getMatches();
        assertEquals(1, matches.size());
        assertEquals("Alex", matches.get(0).userName());
        assertEquals(200.0 / 3, matches.get(0).similarityPercentage(), 0.001);
    }

    @Test
    void testNoMatches() {
        QuizResultData current = createResult("Current",
                List.of(0, 1));

        execute(current, List.of());

        assertNotNull(presenter.result);
        assertTrue(presenter.result.getMatches().isEmpty());
        assertNull(presenter.error);
    }

    @Test
    void testInvalidQuizResult() {
        QuizResultData current = createResult("Current",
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

        QuizResultData current = createResult("Current",
                List.of(0, 1));

        interactor.execute(new FindMatchesInputData(current));

        assertEquals("Could not retrieve matches.",
                presenter.error);
        assertNull(presenter.result);
    }

    @Test
    void testAlphabeticalTieBreaking() {
        QuizResultData current = createResult("Current",
                List.of(0, 1));

        QuizResultData sam = createResult("Sam", List.of(0, 1));
        QuizResultData alex = createResult("Alex", List.of(0, 1));

        execute(current, List.of(sam, alex));

        assertEquals("Alex",
                presenter.result.getMatches().get(0).userName());
        assertEquals("Sam",
                presenter.result.getMatches().get(1).userName());
    }
}
