package interface_adapter.find_matches;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.find_matches.FindMatchesOutputData;

import use_case.find_matches.FindMatchesOutputData.MatchData;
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

    @Test
    void formatsMatchCorrectly() {
        MatchData match = new MatchData("Alice", 75.0);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(match), "Robarts Library"));

        assertEquals(
                List.of("Alice — 75.0% similarity"),
                viewModel.getRows());
    }

    @Test
    void displaysCorrectLibraryName() {
        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), "Robarts Library"));

        assertEquals(
                "Robarts Library",
                viewModel.getLibraryName());
    }

    @Test
    void preservesMatchRanking() {
        MatchData first = new MatchData("Alice", 100.0);
        MatchData second = new MatchData("Bob", 50.0);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(first, second), "Robarts Library"));

        assertEquals(
                List.of("Alice — 100.0% similarity",
                        "Bob — 50.0% similarity"),
                viewModel.getRows());
    }

    @Test
    void handlesEmptyMatches() {
        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), "Robarts Library"));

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
                        List.of(new MatchData("Alice", 100.0)),
                        "Robarts Library"));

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
                        List.of(), "Robarts Library"));

        assertNull(viewModel.getError());
    }

    @Test
    void notifiesViewOnSuccess() {
        boolean[] notified = {false};

        viewModel.addPropertyChangeListener(
                event -> notified[0] = true);

        presenter.prepareSuccessView(
                new FindMatchesOutputData(
                        List.of(), "Robarts Library"));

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
