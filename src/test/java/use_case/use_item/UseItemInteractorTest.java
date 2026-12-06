package use_case.use_item;

import entity.Buff;
import entity.GameState;
import entity.Item;
import entity.Player;
import entity.StatEffects;
import org.junit.jupiter.api.Test;
import use_case.GameStateDataAccessInterface;
import use_case.ItemDataAccessInterface;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UseItemInteractorTest {
    @Test
    void usesProteinBarAndRemovesItFromInventory() {
        GameState game = new GameState(1, new Player(50, 100, 50, 50), "residence");
        game.getInventory().add("protein_bar");
        FakeGameState games = new FakeGameState(game);
        FakePresenter presenter = new FakePresenter();

        new UseItemInteractor(games, new FakeItems(), presenter, null)
                .execute(new UseItemInputData("protein_bar"));

        assertEquals(60, game.getPlayer().getEnergy());
        assertTrue(game.getInventory().getItemIds().isEmpty());
        assertEquals("You used Protein Bar.", presenter.output.message());
    }

    @Test
    void refusesItemsThePlayerDoesNotOwnAndFinishedGames() {
        GameState game = GameState.startNew();
        FakeGameState games = new FakeGameState(game);
        FakePresenter presenter = new FakePresenter();
        UseItemInteractor interactor = new UseItemInteractor(games, new FakeItems(), presenter, null);

        interactor.execute(new UseItemInputData("protein_bar"));
        assertEquals("You do not have that item.", presenter.error);

        game.apply(new entity.Outcome.Builder().effects(new StatEffects(-100, 0, 0, 0)).build());
        game.getInventory().add("protein_bar");
        interactor.execute(new UseItemInputData("protein_bar"));
        assertEquals("This game is over.", presenter.error);
    }

    @Test
    void anItemThatWorksOnItsOwnIsNotUsedUp() {
        GameState game = GameState.startNew();
        game.getInventory().add("cheat_sheet");
        FakePresenter presenter = new FakePresenter();

        new UseItemInteractor(new FakeGameState(game), new FakeItems(), presenter, null)
                .execute(new UseItemInputData("cheat_sheet"));

        assertTrue(presenter.error.startsWith("The Cheat Sheet is not something you use by hand."));
        assertTrue(game.getInventory().contains("cheat_sheet"));
    }

    @Test
    void usingEarplugsGetsTheirBuffReadyForTheNextRace() {
        GameState game = GameState.startNew();
        game.getInventory().add("earplugs");
        FakePresenter presenter = new FakePresenter();

        new UseItemInteractor(new FakeGameState(game), new FakeItems(), presenter, null)
                .execute(new UseItemInputData("earplugs"));

        assertEquals(-0.2, game.getBuffModifier("study_spot"), 0.0001);
        assertTrue(presenter.output.inventory().isEmpty());
    }

    @Test
    void aSecondPairOfEarplugsIsKeptForLater() {
        GameState game = GameState.startNew();
        game.getInventory().add("earplugs");
        game.getInventory().add("earplugs");
        FakePresenter presenter = new FakePresenter();
        UseItemInteractor interactor = new UseItemInteractor(new FakeGameState(game), new FakeItems(),
                presenter, null);

        interactor.execute(new UseItemInputData("earplugs"));
        interactor.execute(new UseItemInputData("earplugs"));

        assertEquals("You are already using Earplugs. Keep this one for another time.", presenter.error);
        assertEquals(-0.2, game.getBuffModifier("study_spot"), 0.0001);
        assertEquals(1, game.getInventory().size());
    }

    private static final class FakeGameState implements GameStateDataAccessInterface {
        private GameState game;
        private FakeGameState(GameState game) { this.game = game; }
        @Override public void saveGameState(GameState gameState) { game = gameState; }
        @Override public GameState getGameState() { return game; }
    }

    private static final class FakeItems implements ItemDataAccessInterface {
        private final Map<String, Item> items = Map.of(
                "protein_bar", new Item("protein_bar", "Protein Bar", "", new StatEffects(10, 0, 0, 0)),
                "cheat_sheet", new Item("cheat_sheet", "Cheat Sheet", "It helps at the midterm.",
                        StatEffects.NONE),
                "earplugs", new Item("earplugs", "Earplugs", "", StatEffects.NONE,
                        new Buff("study_spot", -0.2)));
        @Override public Item getItem(String itemId) { return items.get(itemId); }
    }

    private static final class FakePresenter implements UseItemOutputBoundary {
        private UseItemOutputData output;
        private String error;
        @Override public void prepareSuccessView(UseItemOutputData output) { this.output = output; }
        @Override public void prepareFailView(String message) { error = message; }
    }
}
