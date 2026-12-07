package usecase.savegame;

import entity.Game;
import entity.Player;
import entity.SavedGameResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SaveGameInteractorTest {

    private static class InMemoryDataAccess implements SaveGameDataAccess {
        final Map<String, SavedGameResult> saved = new HashMap<>();
        RuntimeException toThrowOnSave;

        @Override
        public void save(SavedGameResult savedResult, String slotName) {
            if (toThrowOnSave != null) {
                throw toThrowOnSave;
            }
            saved.put(slotName, savedResult);
        }

        @Override
        public SavedGameResult load(String slotName) {
            return saved.get(slotName);
        }
    }

    private static class FakePresenter implements SaveGameOutputBoundary {
        String successSlot;
        String failureSlot;
        String failureReason;

        @Override
        public void presentSaveSuccess(String slotName) {
            this.successSlot = slotName;
        }

        @Override
        public void presentSaveFailure(String slotName, String reason) {
            this.failureSlot = slotName;
            this.failureReason = reason;
        }
    }

    private static Game gameWith(String... names) {
        ArrayList<Player> players = new ArrayList<>();
        for (String n : names) players.add(new Player(n));
        return new Game(players);
    }

    @Test
    void saveGame_persistsSavedGameResult() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "slot1");

        assertEquals("slot1", presenter.successSlot);
        assertNull(presenter.failureReason);
        assertTrue(dataAccess.saved.containsKey("slot1"));

        SavedGameResult saved = dataAccess.saved.get("slot1");
        assertNotNull(saved.result());
        assertEquals(0, saved.result().getPlayer1Score());
        assertEquals(0, saved.result().getPlayer2Score());
        assertTrue(saved.result().isDraw());
        assertNotNull(saved.result().getEndedAt());
        assertNotNull(saved.tiles());
    }

    @Test
    void saveGame_trimsSlotName() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "  slot1  ");

        assertEquals("slot1", presenter.successSlot);
        assertTrue(dataAccess.saved.containsKey("slot1"));
    }

    @Test
    void saveGame_rejectsNullGame() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter).saveGame(null, "slot1");

        assertNull(presenter.successSlot);
        assertNotNull(presenter.failureReason);
        assertTrue(dataAccess.saved.isEmpty());
    }

    @Test
    void saveGame_rejectsBlankSlotName() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "   ");

        assertNull(presenter.successSlot);
        assertNotNull(presenter.failureReason);
        assertTrue(dataAccess.saved.isEmpty());
    }

    @Test
    void saveGame_rejectsNullSlotName() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), null);

        assertNull(presenter.successSlot);
        assertNotNull(presenter.failureReason);
        assertTrue(dataAccess.saved.isEmpty());
    }

    @Test
    void saveGame_reportsDataAccessFailure() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        dataAccess.toThrowOnSave = new RuntimeException("Disk full");

        FakePresenter presenter = new FakePresenter();
        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "slot1");

        assertNull(presenter.successSlot);
        assertEquals("slot1", presenter.failureSlot);
        assertEquals("Disk full", presenter.failureReason);
    }
}