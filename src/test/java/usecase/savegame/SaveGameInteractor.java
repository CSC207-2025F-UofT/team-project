package usecase.savegame;

import entity.Game;
import entity.GameResult;
import entity.Player;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SaveGameInteractorTest {

    private static class InMemoryDataAccess implements SaveGameDataAccess {
        final Map<String, GameResult> saved = new HashMap<>();
        Exception toThrowOnSave;

        @Override
        public void save(GameResult result, String slotName) throws IOException {
            if (toThrowOnSave != null) {
                throw (toThrowOnSave instanceof IOException)
                        ? (IOException) toThrowOnSave
                        : new IOException(toThrowOnSave);
            }
            saved.put(slotName, result);
        }

        @Override
        public GameResult load(String slotName) {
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
    void saveGame_persistsGameResult() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        FakePresenter presenter = new FakePresenter();

        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "slot1");

        assertEquals("slot1", presenter.successSlot);
        assertNull(presenter.failureReason);
        assertTrue(dataAccess.saved.containsKey("slot1"));

        GameResult r = dataAccess.saved.get("slot1");
        assertEquals(0, r.getPlayer1Score());
        assertEquals(0, r.getPlayer2Score());
        assertTrue(r.isDraw());
        assertNotNull(r.getEndedAt());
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
        dataAccess.toThrowOnSave = new IOException("Disk full");

        FakePresenter presenter = new FakePresenter();
        new SaveGameInteractor(dataAccess, presenter)
                .saveGame(gameWith("Alice", "Bob"), "slot1");

        assertNull(presenter.successSlot);
        assertEquals("slot1", presenter.failureSlot);
        assertEquals("Disk full", presenter.failureReason);
    }
}