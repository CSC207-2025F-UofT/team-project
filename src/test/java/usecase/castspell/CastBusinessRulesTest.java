package usecase.castspell;

import app.demo.CastDemoGame;
import entity.Game;
import entity.board.Direction;
import frameworks.GameCastDataAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import yuhangusecase.castspell.CastInputData;
import yuhangusecase.castspell.CastInteractor;

import static org.junit.jupiter.api.Assertions.*;

/** Business rules hold when the use case runs without a network room or UI. */
class CastBusinessRulesTest {
    private Game game;
    private RecordingCastOutput output;
    private CastInteractor interactor;

    @BeforeEach void setUp() {
        game = CastDemoGame.create();
        output = new RecordingCastOutput();
        interactor = new CastInteractor(new GameCastDataAccess(game), output);
    }

    @Test void wrongTurnDoesNotSaveRecordOrSend() {
        assertThrows(IllegalStateException.class, () -> interactor.execute(
                new CastInputData("Player 2", 3, 3, 0, Direction.LEFT, 0)));
        assertNull(game.getPendingCast());
        assertFalse(game.getBoard().getTile(3, 3).getCharacterCard().hasCastThisTurn());
        assertFalse(game.getBoard().getTile(2, 3).getCharacterCard().hasCastThisTurn());
        assertEquals(0, output.getSendCount());
    }

    @Test void pendingCastCannotBeOverwrittenByAnotherDirectRequest() {
        interactor.execute(new CastInputData("Player 1", 2, 3, 0, Direction.RIGHT, 0));
        var original = game.getPendingCast();
        assertThrows(IllegalStateException.class, () -> interactor.execute(
                new CastInputData("Player 1", 2, 3, 1, Direction.LEFT, 0)));
        assertSame(original, game.getPendingCast());
        assertEquals(1, output.getSendCount());
        assertEquals(Direction.RIGHT, output.getOutputData().getDirection());
    }

    @Test void nextPlayerCanCastAfterResolutionAndTurnTransition() {
        interactor.execute(new CastInputData("Player 1", 2, 3, 0, Direction.RIGHT, 0));
        game.clearPendingCast();
        game.beginNextTurn();
        interactor.execute(new CastInputData("Player 2", 3, 3, 0, Direction.LEFT, 0));
        assertSame(game.getPlayers().get(1), game.getPendingCast().getPlayer());
        assertTrue(game.getBoard().getTile(3, 3).getCharacterCard().hasCastThisTurn());
        assertEquals(2, output.getSendCount());
    }
}
