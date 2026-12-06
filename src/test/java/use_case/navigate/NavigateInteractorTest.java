package use_case.navigate;

import entity.GameState;
import entity.GameStatus;
import entity.Location;
import entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.AutoSave;
import use_case.GamePersistenceException;
import use_case.GameStateDataAccessInterface;
import use_case.LocationDataAccessInterface;
import use_case.SaveGameDataAccessInterface;
import use_case.SavedGameSummary;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NavigateInteractorTest {

    private static class FakeGameState implements GameStateDataAccessInterface {
        private GameState game;
        private int timesSaved;

        @Override
        public void saveGameState(GameState gameState) {
            game = gameState;
            timesSaved++;
        }

        @Override
        public GameState getGameState() {
            return game;
        }
    }

    /** Residence (always open), Bahen (Days 1-6) and Exam Hall (Days 3 and 6). */
    private static class FakeLocations implements LocationDataAccessInterface {
        private final List<Location> all = List.of(
                new Location("residence", "Residence", "Home.", Set.of(), false, List.of(), List.of()),
                new Location("bahen", "Bahen Centre", "Labs.", Set.of(1, 2, 3, 4, 5, 6), false,
                        List.of(), List.of()),
                new Location("exam_hall", "Exam Hall", "Desks.", Set.of(3, 6), false, List.of(), List.of()));

        @Override
        public Location getLocation(String locationId) {
            for (Location location : all) {
                if (location.getId().equals(locationId)) {
                    return location;
                }
            }
            return null;
        }

        @Override
        public List<Location> getAllLocations() {
            return all;
        }
    }

    private static class FakePresenter implements NavigateOutputBoundary {
        private NavigateOutputData success;
        private MapOutputData map;
        private final List<String> errors = new ArrayList<String>();

        @Override
        public void prepareSuccessView(NavigateOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareMapView(MapOutputData outputData) {
            map = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            errors.add(errorMessage);
        }
    }

    private static class FakeSaves implements SaveGameDataAccessInterface {
        private GameState saved;
        private boolean fail;

        @Override
        public void save(String username, GameState game, String name) throws GamePersistenceException {
            if (fail) {
                throw new GamePersistenceException("disk full", new RuntimeException());
            }
            saved = game;
        }

        @Override
        public Optional<GameState> loadLatest(String username) {
            return Optional.empty();
        }

        @Override
        public Optional<GameState> load(String username, UUID runId) {
            return Optional.empty();
        }

        @Override
        public List<SavedGameSummary> list(String username) {
            return List.of();
        }

        @Override
        public boolean delete(String username, UUID runId) {
            return false;
        }
    }

    private FakeGameState gameState;
    private FakePresenter presenter;
    private FakeSaves saves;
    private NavigateInteractor interactor;

    @BeforeEach
    void setUp() {
        gameState = new FakeGameState();
        gameState.game = GameState.startNew();
        presenter = new FakePresenter();
        saves = new FakeSaves();
        interactor = new NavigateInteractor(gameState, new FakeLocations(), presenter,
                new AutoSave(saves, () -> "player"));
    }

    private void startOnDay(int day, int energy) {
        gameState.game = new GameState(day, new Player(energy, 100, 50, 50), "residence");
    }

    private void walkTo(String locationId) {
        interactor.execute(new NavigateInputData(locationId));
    }

    @Test
    void walkingMovesThePlayerAndCostsFiveEnergy() {
        walkTo("bahen");

        GameState game = gameState.getGameState();
        assertEquals("bahen", game.getCurrentLocationId());
        assertEquals(95, game.getPlayer().getEnergy());
        assertEquals(1, gameState.timesSaved);

        assertNotNull(presenter.success);
        assertEquals("bahen", presenter.success.locationId());
        assertEquals("Bahen Centre", presenter.success.locationName());
        assertEquals("Labs.", presenter.success.description());
        assertEquals(5, presenter.success.energySpent());
        assertEquals(95, presenter.success.energy());
        assertEquals(GameStatus.IN_PROGRESS, presenter.success.status());
        assertTrue(presenter.errors.isEmpty());
    }

    @Test
    void walkingDoesNotUseATimeBlock() {
        walkTo("bahen");

        assertEquals(GameState.TIME_BLOCK_PER_DAY, gameState.getGameState().getRemainingTimeBlocks());
    }

    @Test
    void aClosedBuildingGivesTheReasonAndCostsNothing() {
        startOnDay(7, 100);

        walkTo("bahen");

        assertEquals(List.of("Bahen Centre is closed today. It is only open on Days 1, 2, 3, 4, 5 and 6."),
                presenter.errors);
        assertNull(presenter.success);
        assertEquals("residence", gameState.getGameState().getCurrentLocationId());
        assertEquals(100, gameState.getGameState().getPlayer().getEnergy());
        assertEquals(0, gameState.timesSaved);
    }

    @Test
    void theExamHallIsOpenOnlyOnDaysThreeAndSix() {
        startOnDay(2, 100);
        walkTo("exam_hall");
        assertNull(presenter.success);

        startOnDay(3, 100);
        walkTo("exam_hall");
        assertEquals("exam_hall", gameState.getGameState().getCurrentLocationId());
    }

    @Test
    void tooTiredToWalkIsRefusedAndCostsNothing() {
        startOnDay(1, 4);

        walkTo("bahen");

        assertEquals(1, presenter.errors.size());
        assertTrue(presenter.errors.get(0).startsWith("You're too tired"));
        assertNull(presenter.success);
        assertEquals(4, gameState.getGameState().getPlayer().getEnergy());
        assertEquals("residence", gameState.getGameState().getCurrentLocationId());
    }

    @Test
    void walkingOnYourLastEnergyLosesTheGameAndAutosavesIt() {
        startOnDay(1, 5);

        walkTo("bahen");

        assertEquals(GameStatus.LOST, presenter.success.status());
        assertEquals(0, presenter.success.energy());
        assertNotNull(saves.saved);
        assertEquals(GameStatus.LOST, saves.saved.getStatus());
    }

    @Test
    void anOrdinaryWalkIsNotAutosaved() {
        walkTo("bahen");

        assertNull(saves.saved);
    }

    @Test
    void aFailedAutosaveIsReportedAfterTheWalk() {
        startOnDay(1, 5);
        saves.fail = true;

        walkTo("bahen");

        assertNotNull(presenter.success);
        assertEquals(List.of("Autosave failed. Please save manually."), presenter.errors);
    }

    @Test
    void walkingToWhereYouAlreadyAreOpensItAgainForFree() {
        walkTo("residence");

        assertTrue(presenter.errors.isEmpty());
        assertEquals("residence", presenter.success.locationId());
        assertEquals(0, presenter.success.energySpent());
        assertEquals(100, gameState.getGameState().getPlayer().getEnergy());
    }

    @Test
    void anUnknownBuildingIsRefused() {
        walkTo("narnia");

        assertEquals(1, presenter.errors.size());
        assertNull(presenter.success);
    }

    @Test
    void walkingNeedsAGameInProgress() {
        gameState.game = null;
        walkTo("bahen");
        assertEquals(1, presenter.errors.size());

        startOnDay(1, 5);
        walkTo("bahen");          // collapses: the game is now lost
        presenter.success = null;
        walkTo("residence");
        assertNull(presenter.success);
        assertEquals("This game is over. Start a new game to keep playing.",
                presenter.errors.get(presenter.errors.size() - 1));
    }

    @Test
    void theMapListsEveryBuildingWithTodaysClosures() {
        startOnDay(7, 100);

        interactor.showMap();

        MapOutputData map = presenter.map;
        assertEquals("residence", map.currentLocationId());
        assertEquals(GameState.BASE_TRAVEL_ENERGY, map.travelEnergyCost());
        assertEquals(List.of("residence", "bahen", "exam_hall"),
                map.buildings().stream().map(MapOutputData.Building::id).toList());
        assertTrue(map.buildings().get(0).isOpen());
        assertFalse(map.buildings().get(1).isOpen());
        assertFalse(map.buildings().get(2).isOpen());
        assertNotNull(map.buildings().get(1).closedReason());
    }

    @Test
    void theMapFollowsThePlayer() {
        startOnDay(3, 100);
        walkTo("exam_hall");

        interactor.showMap();

        assertEquals("exam_hall", presenter.map.currentLocationId());
        assertTrue(presenter.map.buildings().get(2).isOpen());
    }

    @Test
    void theMapBeforeAnyGameHasNoCurrentLocation() {
        gameState.game = null;

        interactor.showMap();

        assertNull(presenter.map.currentLocationId());
        assertEquals(3, presenter.map.buildings().size());
    }
}
