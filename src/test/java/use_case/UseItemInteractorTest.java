package use_case;

import entity.Game;
import org.junit.jupiter.api.Test;
import support.GameFixtures;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UseItemInteractorTest {

    private GameOutputData output;

    @Test
    void testUnlockDoor() {
        Game game = GameFixtures.drawerGame();
        game.interact("drawer", "open", Optional.empty());

        UseItemInteractor interactor = new UseItemInteractor(
                new GameContext(game),
                new GameOutputAssembler(),
                data -> output = data);

        interactor.execute("door");

        assertNotNull(output);
        assertTrue(game.currentRoom().doorLock().isUnlocked());
        assertTrue(output.locks().get(0).unlocked());
        assertEquals("The laboratory door opens.", output.message());
        assertEquals(1, output.inventory().size());
    }

    @Test
    void testMissingItem() {
        Game game = GameFixtures.drawerGame();

        UseItemInteractor interactor = new UseItemInteractor(
                new GameContext(game),
                new GameOutputAssembler(),
                data -> output = data);

        interactor.execute("door");

        assertNotNull(output);
        assertFalse(game.currentRoom().doorLock().isUnlocked());
        assertFalse(output.locks().get(0).unlocked());
        assertTrue(output.inventory().isEmpty());
        assertEquals("You do not hold every required item.", output.message());
    }

    @Test
    void testNoGame() {
        UseItemInteractor interactor = new UseItemInteractor(
                new GameContext(),
                new GameOutputAssembler(),
                data -> output = data);

        interactor.execute("door");

        assertNotNull(output);
        assertTrue(output.roomId().isEmpty());
        assertFalse(output.canMove());
        assertEquals("Choose a story or load a game first.", output.message());
    }
}
