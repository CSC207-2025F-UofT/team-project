package usecase.startgame;

import entity.Game;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartGameInteractorTest {

    private static class RecordingPresenter implements StartGameOutputBoundary {
        Game started;
        String failure;
        public void presentGameStarted(Game game) { this.started = game; }
        public void presentStartFailure(String reason) { this.failure = reason; }
    }

    @Test
    void startGame_createsGameOnValidInput() {
        RecordingPresenter p = new RecordingPresenter();
        new StartGameInteractor(p).startGame("Alice", "Bob");

        assertNull(p.failure);
        assertNotNull(p.started);
    }

    @Test
    void startGame_rejectsBlankNames() {
        RecordingPresenter p = new RecordingPresenter();
        new StartGameInteractor(p).startGame("", "Bob");

        assertNull(p.started);
        assertNotNull(p.failure);
    }

    @Test
    void startGame_rejectsDuplicateNames() {
        RecordingPresenter p = new RecordingPresenter();
        new StartGameInteractor(p).startGame("Alice", "Alice");

        assertNull(p.started);
        assertNotNull(p.failure);
    }
}
