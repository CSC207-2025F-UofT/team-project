package usecase.loadgame;

import entity.Game;
import entity.Player;
import entity.SavedGameResult;
import org.junit.jupiter.api.Test;
import usecase.savegame.SaveGameDataAccess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoadGameInteractorTest {

    private static class InMemoryDataAccess implements SaveGameDataAccess {
        final Map<String, SavedGameResult> saved = new HashMap<>();
        RuntimeException toThrowOnLoad;

        @Override
        public void save(SavedGameResult savedResult, String slotName) {
            saved.put(slotName, savedResult);
        }

        @Override
        public SavedGameResult load(String slotName) {
            if (toThrowOnLoad != null) {
                throw toThrowOnLoad;
            }
            return saved.get(slotName);
        }
    }

    private static class FakePresenter implements LoadGameOutputBoundary {
        SavedGameResult loaded;
        String failureSlot;
        String failureReason;

        @Override
        public void presentResultLoaded(SavedGameResult savedResult) {
            this.loaded = savedResult;
        }

        @Override
        public void presentLoadFailure(String slotName, String reason) {
            this.failureSlot = slotName;
            this.failureReason = reason;
        }
    }

    private static SavedGameResult sampleSaved() {
        ArrayList<Player> players = new ArrayList<>();
        players.add(new Player("Alice"));
        players.add(new Player("Bob"));
        return new SavedGameResult(new Game(players).finish(), List.of());
    }

    @Test
    void loadResult_successPath() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        dataAccess.saved.put("slot1", sampleSaved());
        FakePresenter presenter = new FakePresenter();

        new LoadGameInteractor(dataAccess, presenter).loadResult("slot1");

        assertNull(presenter.failureReason);
        assertNotNull(presenter.loaded);
        assertEquals(0, presenter.loaded.result().getPlayer1Score());
        assertTrue(presenter.loaded.result().isDraw());
    }

    @Test
    void loadResult_trimsSlotName() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        dataAccess.saved.put("slot1", sampleSaved());
        FakePresenter presenter = new FakePresenter();

        new LoadGameInteractor(dataAccess, presenter).loadResult("  slot1  ");

        assertNull(presenter.failureReason);
        assertNotNull(presenter.loaded);
    }

    @Test
    void loadResult_rejectsBlankSlotName() {
        FakePresenter presenter = new FakePresenter();
        new LoadGameInteractor(new InMemoryDataAccess(), presenter).loadResult("   ");

        assertNull(presenter.loaded);
        assertNotNull(presenter.failureReason);
    }

    @Test
    void loadResult_reportsMissingSlot() {
        FakePresenter presenter = new FakePresenter();
        new LoadGameInteractor(new InMemoryDataAccess(), presenter).loadResult("nope");

        assertNull(presenter.loaded);
        assertNotNull(presenter.failureReason);
    }

    @Test
    void loadResult_reportsDataAccessFailure() {
        InMemoryDataAccess dataAccess = new InMemoryDataAccess();
        dataAccess.toThrowOnLoad = new RuntimeException("File corrupted");
        FakePresenter presenter = new FakePresenter();

        new LoadGameInteractor(dataAccess, presenter).loadResult("slot1");

        assertNull(presenter.loaded);
        assertEquals("slot1", presenter.failureSlot);
        assertEquals("File corrupted", presenter.failureReason);
    }
}