package usecase.endgame;

import entity.Game;
import entity.GameResult;
import entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class EndGameInteractorTest {

    private static class FakePresenter implements EndGameOutputBoundary {
        GameResult result;
        String failure;

        @Override
        public void presentGameEnded(GameResult result) {
            this.result = result;
        }

        @Override
        public void presentEndFailure(String reason) {
            this.failure = reason;
        }
    }

    private static Game gameWith(String... names) {
        ArrayList<Player> players = new ArrayList<>();
        for (String n : names) players.add(new Player(n));
        return new Game(players);
    }

    @Test
    void endGame_producesGameResult_withBothPlayersAndZeroScores() {
        Game game = gameWith("Alice", "Bob");
        FakePresenter presenter = new FakePresenter();

        new EndGameInteractor(presenter).endGame(game);

        assertNull(presenter.failure);
        assertNotNull(presenter.result);

        GameResult r = presenter.result;
        // 空棋盘上双方 0 分，所以是平局
        assertEquals(0, r.getPlayer1Score());
        assertEquals(0, r.getPlayer2Score());
        assertTrue(r.isDraw());
        assertNotNull(r.getEndedAt());

        // 两个名字都在（不依赖先后）
        var names = java.util.Set.of(r.getPlayer1Name(), r.getPlayer2Name());
        assertEquals(java.util.Set.of("Alice", "Bob"), names);
    }

    @Test
    void endGame_rejectsNullGame() {
        FakePresenter presenter = new FakePresenter();
        new EndGameInteractor(presenter).endGame(null);

        assertNull(presenter.result);
        assertNotNull(presenter.failure);
    }

    @Test
    void endGame_reportsFailureWhenFinishThrows() {
        // finish() 里 players.get(0)/get(1) 对空 Game 会 IndexOutOfBounds
        Game malformed = new Game(new ArrayList<>());
        FakePresenter presenter = new FakePresenter();

        new EndGameInteractor(presenter).endGame(malformed);

        assertNull(presenter.result);
        assertNotNull(presenter.failure);
    }
}