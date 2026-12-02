package interface_adapter.find_matches;

import entity.Library;
import entity.Match;
import entity.QuizResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.find_matches.FindMatchesOutputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FindMatchesPresenterTest {

    private FindMatchesViewModel viewModel;
    private FindMatchesPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new FindMatchesViewModel();
        presenter = new FindMatchesPresenter(viewModel);
    }

    private Match createMatch(String username, double similarity) {
        QuizResult result = new QuizResult(
                username,
                LocalDate.now(),
                List.of(0, 1, 2),
                Library.ROBARTS
        );

        return new Match(result, similarity);
    }

    @Test
    void formatsMatchCorrectly() {
        Match match = createMatch("Alice", 75.0);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(match), Library.ROBARTS));

        assertEquals(
                List.of("Alice — 75.0% similarity"),
                viewModel.getRows());
    }

    @Test
    void displaysCorrectLibraryName() {
        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), Library.ROBARTS));

        assertEquals(
                Library.ROBARTS.getDisplayName(),
                viewModel.getLibraryName());
    }

    @Test
    void preservesMatchRanking() {
        Match first = createMatch("Alice", 100.0);
        Match second = createMatch("Bob", 50.0);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(first, second), Library.ROBARTS));

        assertEquals(
                List.of("Alice — 100.0% similarity",
                        "Bob — 50.0% similarity"),
                viewModel.getRows());
    }

    @Test
    void handlesEmptyMatches() {
        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), Library.ROBARTS));

        assertTrue(viewModel.getRows().isEmpty());
        assertNull(viewModel.getError());
    }

    @Test
    void displaysErrorMessage() {
        presenter.prepareFailView("Could not retrieve matches.");

        assertEquals("Could not retrieve matches.",
                viewModel.getError());
    }

    @Test
    void failureClearsPreviousResults() {
        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(createMatch("Alice", 100.0)),
                        Library.ROBARTS));

        presenter.prepareFailView("Database error.");

        assertTrue(viewModel.getRows().isEmpty());
        assertNull(viewModel.getLibraryName());
        assertEquals("Database error.", viewModel.getError());
    }

    @Test
    void successClearsPreviousError() {
        presenter.prepareFailView("Database error.");

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), Library.ROBARTS));

        assertNull(viewModel.getError());
    }

    @Test
    void notifiesViewOnSuccess() {
        boolean[] notified = {false};

        viewModel.addPropertyChangeListener(
                event -> notified[0] = true);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), Library.ROBARTS));

        assertTrue(notified[0]);
    }

    @Test
    void notifiesViewOnFailure() {
        boolean[] notified = {false};

        viewModel.addPropertyChangeListener(
                event -> notified[0] = true);

        presenter.prepareFailView("Database error.");

        assertTrue(notified[0]);
    }
}
