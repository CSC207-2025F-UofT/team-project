package use_case.view_transcript;

import entity.GameState;
import entity.RunSummary;
import org.junit.jupiter.api.Test;
import use_case.GamePersistenceException;
import use_case.TranscriptDataAccessInterface;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ViewTranscriptInteractorTest {
    @Test
    void currentTranscriptUsesTheActiveGame() {
        GameState game = GameState.startNew();
        game.apply(new entity.Outcome.Builder().message("Walked.").build());
        FakePresenter presenter = new FakePresenter();

        new ViewTranscriptInteractor(new FakeGame(game), new FakeTranscripts(), presenter, () -> "alice")
                .viewCurrent();

        assertNotNull(presenter.transcript);
        assertEquals(1, presenter.transcript.events().size());
    }

    @Test
    void rejectsMissingGameAndMissingAccount() {
        FakePresenter presenter = new FakePresenter();
        ViewTranscriptInteractor noGame = new ViewTranscriptInteractor(
                new FakeGame(null), new FakeTranscripts(), presenter, () -> "alice");
        noGame.viewCurrent();
        assertEquals("Start or load a game before viewing its transcript.", presenter.error);

        ViewTranscriptInteractor noAccount = new ViewTranscriptInteractor(
                new FakeGame(null), new FakeTranscripts(), presenter, () -> "");
        noAccount.listPastRuns();
        assertEquals("Sign in to view past runs.", presenter.pastRunsError);
    }

    @Test
    void reportsMissingRunAndDaoFailure() {
        FakePresenter presenter = new FakePresenter();
        ViewTranscriptInteractor missing = new ViewTranscriptInteractor(
                new FakeGame(null), new FakeTranscripts(), presenter, () -> "alice");
        missing.view(UUID.randomUUID());
        assertEquals("That past run is no longer available.", presenter.error);

        ViewTranscriptInteractor failure = new ViewTranscriptInteractor(
                new FakeGame(null), new FailingTranscripts(), presenter, () -> "alice");
        failure.listPastRuns();
        assertEquals("Couldn't list past runs.", presenter.pastRunsError);
    }

    private static final class FakePresenter implements ViewTranscriptOutputBoundary {
        private TranscriptOutputData transcript;
        private String error;
        private String pastRunsError;
        @Override public void prepareTranscriptView(TranscriptOutputData output) { transcript = output; }
        @Override public void preparePastRunsView(List<PastRunOutputData> runs) { }
        @Override public void prepareFailView(String message) { error = message; }
        @Override public void preparePastRunsFailView(String message) { pastRunsError = message; }
    }

    private static final class FakeGame implements use_case.GameStateDataAccessInterface {
        private GameState game;
        private FakeGame(GameState game) { this.game = game; }
        @Override public void saveGameState(GameState gameState) { game = gameState; }
        @Override public GameState getGameState() { return game; }
    }

    private static class FakeTranscripts implements TranscriptDataAccessInterface {
        @Override public List<RunSummary> listFinishedRuns(String username) throws GamePersistenceException { return List.of(); }
        @Override public TranscriptData readTranscript(String username, UUID runId) throws GamePersistenceException { return null; }
    }

    private static final class FailingTranscripts extends FakeTranscripts {
        @Override public List<RunSummary> listFinishedRuns(String username) throws GamePersistenceException {
            throw new GamePersistenceException("failed", new RuntimeException());
        }
    }
}
