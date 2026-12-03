package usecase.endturn;

import entity.Game;
import entity.GameResult;
import entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class EndTurnInteractorTest {

    private static class FakePresenter implements EndTurnOutputBoundary {
        Player nextPlayer;
        GameResult standing;
        GameResult endedResult;
        String failure;

        @Override
        public void presentTurnEnded(Player nextPlayer, GameResult standing) {
            this.nextPlayer = nextPlayer;
            this.standing = standing;
        }

        @Override
        public void presentGameEnded(GameResult result) {
            this.endedResult = result;
        }

        @Override
        public void presentEndTurnFailure(String reason) {
            this.failure = reason;
        }
    }

    private static Game gameWith(String... names) {
        ArrayList<Player> players = new ArrayList<>();
        for (String n : names) players.add(new Player(n));
        Game game = new Game(players);
        game.dealInitialHands(5);
        return game;
    }

    @Test
    void endTurn_advancesToNextPlayer() {
        Game game = gameWith("Alice", "Bob");
        FakePresenter presenter = new FakePresenter();

        new EndTurnInteractor(presenter).endTurn(game);

        assertNull(presenter.failure);
        assertNull(presenter.endedResult);
        assertNotNull(presenter.nextPlayer);
        assertEquals("Bob", presenter.nextPlayer.getName());
        assertEquals("Bob", game.getCurrentPlayer().getName());
        assertNotNull(presenter.standing);
    }

    @Test
    void endTurn_presentsGameEndedWhenAlreadyFinished() {
        Game game = gameWith("Alice", "Bob");
        game.markFinished();
        FakePresenter presenter = new FakePresenter();

        new EndTurnInteractor(presenter).endTurn(game);

        assertNull(presenter.failure);
        assertNull(presenter.nextPlayer);
        assertNotNull(presenter.endedResult);
        assertEquals("Alice", game.getCurrentPlayer().getName());
    }

    @Test
    void endTurn_rejectsNullGame() {
        FakePresenter presenter = new FakePresenter();
        new EndTurnInteractor(presenter).endTurn(null);

        assertNull(presenter.nextPlayer);
        assertNull(presenter.endedResult);
        assertNotNull(presenter.failure);
    }
}