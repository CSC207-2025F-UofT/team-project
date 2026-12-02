package usecase.endturn;

import entity.Game;
import entity.GameResult;
import entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class EndTurnInteractorTest {

    private static class FakePresenter implements EndTurnOutputBoundary {
        Player next;
        GameResult standing;
        String failure;
        public void presentTurnEnded(Player p, GameResult s) { next = p; standing = s; }
        public void presentEndTurnFailure(String r) { failure = r; }
    }

    private static Game gameWith(String... names) {
        ArrayList<Player> ps = new ArrayList<>();
        for (String n : names) ps.add(new Player(n));
        return new Game(ps);
    }

    @Test
    void endTurn_drawsForCurrentPlayer_andAdvancesTurn() {
        Game game = gameWith("Alice", "Bob");
        game.dealInitialHands(5);
        FakePresenter p = new FakePresenter();

        new EndTurnInteractor(p).endTurn(game);

        assertNull(p.failure);
        assertNotNull(p.next);
        assertNotNull(p.standing);
        assertEquals(6, game.getHandCards(game.getPlayers().get(0)).size());
        assertEquals("Bob", game.getCurrentPlayer().getName());
        assertEquals(5, game.getHandCards(game.getPlayers().get(1)).size());
    }

    @Test
    void endTurn_rejectsNullGame() {
        FakePresenter p = new FakePresenter();
        new EndTurnInteractor(p).endTurn(null);
        assertNull(p.next);
        assertNotNull(p.failure);
    }

    @Test
    void endTurn_doesNotCrashWhenDrawPileEmpty() {
        Game game = gameWith("Alice", "Bob");
        game.dealInitialHands(100);
        FakePresenter p = new FakePresenter();

        new EndTurnInteractor(p).endTurn(game);

        assertNull(p.failure);
        assertEquals("Bob", game.getCurrentPlayer().getName());
    }
}