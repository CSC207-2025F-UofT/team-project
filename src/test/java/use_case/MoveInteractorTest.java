package use_case;

import entity.Game;
import entity.GameStatus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import support.MovementFixtures;
import static org.junit.jupiter.api.Assertions.*;

class MoveInteractorTest {
    @Test
    void missingGamePresentsFreshMenuFeedbackForEveryAttempt() {
        List<GameOutputData> outputs = new ArrayList<>();
        MoveInteractor move = new MoveInteractor(new GameContext(), new GameOutputAssembler(), outputs::add);

        move.execute();
        move.execute();

        assertEquals(2, outputs.size());
        assertNotSame(outputs.get(0), outputs.get(1));
        for (GameOutputData data : outputs) {
            assertTrue(data.roomId().isEmpty());
            assertFalse(data.canMove());
            assertFalse(data.finalRoom());
            assertFalse(data.escaped());
            assertTrue(data.inventory().isEmpty());
            assertTrue(data.message().contains("Choose a story or load a game"));
        }
    }

    @Test
    void eachBlockedAttemptPresentsCurrentInventoryAndGateProgress() {
        Game game = MovementFixtures.twoRoomGame();
        List<GameOutputData> outputs = new ArrayList<>();
        MoveInteractor move = new MoveInteractor(new GameContext(game), new GameOutputAssembler(), outputs::add);

        move.execute();
        game.useItems("first-door");
        move.execute();

        assertEquals(2, outputs.size());
        GameOutputData doorBlocked = outputs.get(0);
        GameOutputData questionBlocked = outputs.get(1);
        assertNotSame(doorBlocked, questionBlocked);
        assertTrue(doorBlocked.message().contains("Unlock the door"));
        assertTrue(questionBlocked.message().contains("Pass the exit question"));
        assertFalse(doorBlocked.locks().get(0).unlocked());
        assertTrue(questionBlocked.locks().get(0).unlocked());
        assertEquals("first", questionBlocked.roomId().orElseThrow());
        assertEquals(1, questionBlocked.inventory().size());
        assertFalse(questionBlocked.canMove());
        assertFalse(questionBlocked.message().contains("Obtained:"));
    }

    @Test
    void movementPublishesDestinationInventoryBeforeTheOutputCallbackRuns() {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        List<GameOutputData> outputs = new ArrayList<>();
        MoveInteractor move = new MoveInteractor(new GameContext(game), new GameOutputAssembler(), data -> {
            assertEquals("second", game.currentRoomId());
            assertTrue(game.currentRoom().findCollectable("second-key").isEmpty());
            assertEquals(2, game.inventoryItems().size());
            outputs.add(data);
        });

        move.execute();

        assertEquals(1, outputs.size());
        GameOutputData data = outputs.get(0);
        assertEquals("second", data.roomId().orElseThrow());
        assertTrue(data.finalRoom());
        assertFalse(data.canMove());
        assertFalse(data.escaped());
        assertTrue(data.narrative().contains("second description"));
        assertEquals(2, data.inventory().size());
        assertTrue(data.message().contains("Obtained: second-key label."));
        assertFalse(data.message().contains("first-key label"));
        assertTrue(data.activeTrivia().isEmpty());
    }

    @Test
    void escapedAttemptsStillPublishFreshOutputWithoutReplayingObtainedItems() {
        Game game = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(game);
        game.move();
        MovementFixtures.completeGates(game);
        List<GameOutputData> outputs = new ArrayList<>();
        MoveInteractor move = new MoveInteractor(new GameContext(game), new GameOutputAssembler(), outputs::add);

        move.execute();
        move.execute();

        assertEquals(GameStatus.ESCAPED, game.status());
        assertEquals(2, outputs.size());
        assertNotSame(outputs.get(0), outputs.get(1));
        assertEquals("You escaped!", outputs.get(0).message());
        assertTrue(outputs.get(1).message().contains("already escaped"));
        for (GameOutputData data : outputs) {
            assertTrue(data.escaped());
            assertFalse(data.canMove());
            assertEquals(2, data.inventory().size());
            assertFalse(data.message().contains("Obtained:"));
        }
    }

    @Test
    void interactorUsesReplacementSessionRatherThanTheGameAtConstructionTime() {
        Game old = MovementFixtures.twoRoomGame();
        GameContext context = new GameContext(old);
        List<GameOutputData> outputs = new ArrayList<>();
        MoveInteractor move = new MoveInteractor(context, new GameOutputAssembler(), outputs::add);
        move.execute();
        Game replacement = MovementFixtures.twoRoomGame();
        MovementFixtures.completeGates(replacement);
        context.replace(replacement);

        move.execute();

        assertEquals("first", old.currentRoomId());
        assertEquals("second", replacement.currentRoomId());
        assertSame(replacement, context.requireCurrent());
        assertEquals("second", outputs.get(1).roomId().orElseThrow());
        assertEquals(1, old.inventoryItems().size());
    }
}
