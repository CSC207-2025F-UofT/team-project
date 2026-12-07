package app.demo;

import entity.Game;
import entity.Player;
import entity.card.CharacterCardFactory;
import entity.card.SpellCardFactory;

import java.util.ArrayList;
import java.util.List;

/** A prepared board for Cast integration, separate from normal match setup. */
public final class CastDemoGame {
    private CastDemoGame() { }

    public static Game create() {
        return createWithHandSize(5);
    }

    /** Full demo hands guarantee that both players can try every reaction. */
    public static Game createResponseDemo() {
        return createWithHandSize(Integer.MAX_VALUE);
    }

    private static Game createWithHandSize(int handSize) {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Game game = new Game(new ArrayList<>(List.of(first, second)));
        game.dealInitialHands(handSize);
        var board = game.getBoard();
        var characters = new CharacterCardFactory();
        var spells = new SpellCardFactory();
        board.playCard(2, 3, characters.create(first, "Aki"));
        board.playCard(2, 3, spells.create(first, "Fireball"));
        board.playCard(2, 3, spells.create(first, "Magic Missiles"));
        board.playCard(3, 3, characters.create(second, "Kia"));
        board.playCard(3, 3, spells.create(second, "Fireball"));
        return game;
    }
}
