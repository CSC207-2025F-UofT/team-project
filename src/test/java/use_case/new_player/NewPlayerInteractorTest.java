package use_case.new_player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import entity.Player;
import entity.PlayerFactory;
import use_case.make_new_player.*;

class NewPlayerInteractorTest {

    /**
     * In-memory stand-in for the real file-based DAO, so the test never touches the disk.
     */
    private static class FakeDataAccess implements NewPlayerDataAccessInterface {
        private final Map<String, Player> players = new HashMap<>();
        private int saveCount = 0;

        @Override
        public boolean existsByName(String username) {
            return players.containsKey(username);
        }

        @Override
        public Player get(String username) {
            return players.get(username);
        }

        @Override
        public void save(Player player) {
            players.put(player.getName(), player);
            saveCount++;
        }
    }

    /**
     * Records what the interactor tells the presenter, so each test can assert on it afterwards.
     */
    private static class RecordingPresenter implements NewPlayerOutputBoundary {
        private NewPlayerOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(NewPlayerOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }

    @Test
    void newPlayerIsCreatedAndSaved() {
        final FakeDataAccess dao = new FakeDataAccess();
        final RecordingPresenter presenter = new RecordingPresenter();
        final NewPlayerInteractor interactor =
                new NewPlayerInteractor(dao, presenter, new PlayerFactory());

        interactor.execute(new NewPlayerInputData("Will"));

        assertEquals("Will", presenter.successData.getUsername());
        assertNull(presenter.failMessage);
        assertTrue(dao.existsByName("Will"));
        assertEquals(1, dao.saveCount);
    }

    @Test
    void existingPlayerIsLoadedNotOverwritten() {
        final FakeDataAccess dao = new FakeDataAccess();
        final Player existing = new Player("Will", 50, 2, 1, 1, 1, new int[]{0, 1, 0, 0, 0});
        dao.save(existing);
        final RecordingPresenter presenter = new RecordingPresenter();
        final NewPlayerInteractor interactor =
                new NewPlayerInteractor(dao, presenter, new PlayerFactory());

        interactor.execute(new NewPlayerInputData("Will"));

        assertEquals("Will", presenter.successData.getUsername());
        assertNull(presenter.failMessage);
        assertEquals(1, dao.saveCount, "an existing player must not be saved again");
        assertSame(existing, dao.get("Will"), "the stored player's stats must be kept");
    }

    @Test
    void emptyUsernameFails() {
        final FakeDataAccess dao = new FakeDataAccess();
        final RecordingPresenter presenter = new RecordingPresenter();
        final NewPlayerInteractor interactor =
                new NewPlayerInteractor(dao, presenter, new PlayerFactory());

        interactor.execute(new NewPlayerInputData(""));

        assertEquals("Username cannot be empty", presenter.failMessage);
        assertNull(presenter.successData);
        assertEquals(0, dao.saveCount);
    }
    private String failureFor(String username) {
        final FakeDataAccess dao = new FakeDataAccess();
        final RecordingPresenter presenter = new RecordingPresenter();
        new NewPlayerInteractor(dao, presenter, new PlayerFactory())
                .execute(new NewPlayerInputData(username));
        assertNull(presenter.successData);
        assertEquals(0, dao.saveCount);
        return presenter.failMessage;
    }

    @Test
    void spacesOnlyUsernameFails() {
        assertEquals("Username cannot only be spaces", failureFor(" "));
        assertEquals("Username cannot only be spaces", failureFor("     "));
    }

    @Test
    void usernameOverTwentyCharactersFails() {
        assertEquals("Username cannot exceed 20 characters", failureFor("a".repeat(21)));
    }

    @Test
    void usernameOfExactlyTwentyCharactersIsAccepted() {
        final RecordingPresenter presenter = new RecordingPresenter();
        new NewPlayerInteractor(new FakeDataAccess(), presenter, new PlayerFactory())
                .execute(new NewPlayerInputData("a".repeat(20)));
        assertNull(presenter.failMessage);
    }
}