package use_case.don_note;

import entity.GameState;
import entity.Location;
import entity.Outcome;
import entity.Player;
import entity.StatEffects;
import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.GameStateDataAccessInterface;
import use_case.LocationDataAccessInterface;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DonNoteInteractorTest {

    private static class FakeGameStateDataAccess implements GameStateDataAccessInterface {
        private GameState gameState;

        @Override
        public void saveGameState(GameState gameState) {
            this.gameState = gameState;
        }

        @Override
        public GameState getGameState() {
            return gameState;
        }
    }

    /** A small campus: one normal building, one that is rarely open, one that shuts in bad weather. */
    private static class FakeLocationDataAccess implements LocationDataAccessInterface {
        private final List<Location> locations = new ArrayList<Location>();

        FakeLocationDataAccess() {
            Set<Integer> everyDay = new HashSet<Integer>();
            Set<Integer> examDays = new HashSet<Integer>();
            examDays.add(3);
            examDays.add(6);
            Set<Integer> allButTheLast = new HashSet<Integer>();
            for (int day = 1; day <= 6; day++) {
                allButTheLast.add(day);
            }
            List<String> nothing = new ArrayList<String>();
            locations.add(new Location("residence", "Residence", "", everyDay, false, nothing, nothing));
            locations.add(new Location("bahen", "Bahen Centre", "", allButTheLast, false, nothing, nothing));
            locations.add(new Location("food_trucks", "Food Trucks", "", everyDay, true, nothing, nothing));
            locations.add(new Location("exam_hall", "Exam Centre", "", examDays, false, nothing, nothing));
        }

        @Override
        public Location getLocation(String locationId) {
            for (Location location : locations) {
                if (location.getId().equals(locationId)) {
                    return location;
                }
            }
            return null;
        }

        @Override
        public List<Location> getAllLocations() {
            return locations;
        }
    }

    private static class FakePresenter implements DonNoteOutputBoundary {
        private DonNoteOutputData note;

        @Override
        public void prepareNoteView(DonNoteOutputData outputData) {
            note = outputData;
        }
    }

    private static class FakeUsername implements Supplier<String> {
        private String name = "alice";

        @Override
        public String get() {
            return name;
        }
    }

    private FakeGameStateDataAccess gameStateDataAccess;
    private FakePresenter presenter;
    private FakeUsername username;
    private DonNoteInteractor interactor;

    @BeforeEach
    void setUp() {
        gameStateDataAccess = new FakeGameStateDataAccess();
        presenter = new FakePresenter();
        username = new FakeUsername();
        interactor = new DonNoteInteractor(gameStateDataAccess, new FakeLocationDataAccess(),
                presenter, username);
    }

    /** Puts a game on the given day with the given stats and the same weather all week. */
    private void play(int day, int energy, int sanity, int academic, WeatherCondition condition) {
        GameState game = new GameState(day, new Player(energy, sanity, academic, 50), "residence");
        List<Weather> forecast = new ArrayList<Weather>();
        for (int i = 0; i < GameState.TOTAL_DAYS; i++) {
            forecast.add(Weather.of(condition, 0, 5));
        }
        game.setForecast(forecast);
        gameStateDataAccess.gameState = game;
    }

    @Test
    void withNoGameTheDonSaysNothing() {
        interactor.lookAround();

        assertEquals("", presenter.note.getText());
        assertFalse(presenter.note.isWorried());
    }

    @Test
    void whenTheGameIsOverTheDonSaysNothing() {
        play(2, 80, 80, 50, WeatherCondition.CLOUDY);
        gameStateDataAccess.gameState.apply(new Outcome.Builder()
                .effects(new StatEffects(-100, 0, 0, 0)).build());

        interactor.lookAround();

        assertEquals("", presenter.note.getText());
    }

    @Test
    void dayOneStartsWithAGreetingByName() {
        play(1, 100, 100, 50, WeatherCondition.CLOUDY);

        interactor.lookAround();

        assertEquals("Morning, alice! Day 1. Have a look around campus and find your feet.",
                presenter.note.getText());
        assertFalse(presenter.note.isWorried());
    }

    @Test
    void aPlayerWithoutANameIsStillGreeted() {
        username.name = null;
        play(1, 100, 100, 50, WeatherCondition.CLOUDY);

        interactor.lookAround();

        assertTrue(presenter.note.getText().startsWith("Morning, you!"));
    }

    @Test
    void anExamDayIsPointedOut() {
        play(3, 100, 100, 50, WeatherCondition.CLOUDY);

        interactor.lookAround();

        assertEquals("Morning, alice. Day 3 of 7. Exam Centre is open today, which does not happen often.",
                presenter.note.getText());
    }

    @Test
    void aBuildingThatIsUsuallyOpenIsOnlyMentionedWhenItIsShut() {
        play(2, 100, 100, 50, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertFalse(presenter.note.getText().contains("Bahen"));

        play(7, 100, 100, 70, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertEquals("Last day, alice. Finish strong. Bahen Centre is closed today.",
                presenter.note.getText());
    }

    @Test
    void badWeatherClosesTheFoodTrucksAndMakesWalkingDearer() {
        play(2, 100, 100, 50, WeatherCondition.SNOW);

        interactor.lookAround();

        assertEquals("Morning, alice. Day 2 of 7. The weather has closed Food Trucks today."
                + " Every walk costs 8 Energy in this weather, so plan your route.",
                presenter.note.getText());
    }

    @Test
    void aClearDayIsGoodNews() {
        play(2, 100, 100, 50, WeatherCondition.CLEAR);

        interactor.lookAround();

        assertTrue(presenter.note.getText().endsWith("It is a clear day, so everything is a little easier."));
    }

    @Test
    void aStatThatIsNearlyGoneComesBeforeEverythingElse() {
        play(3, 30, 80, 70, WeatherCondition.RAIN);
        interactor.lookAround();
        assertTrue(presenter.note.isWorried());
        assertTrue(presenter.note.getText().startsWith("You look wiped, alice. A walk costs 6 Energy today"));
        assertFalse(presenter.note.getText().contains("Exam Centre"));

        play(3, 80, 30, 70, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertTrue(presenter.note.getText().startsWith("You are fraying at the edges, alice."));

        play(3, 80, 80, 30, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertTrue(presenter.note.getText().startsWith("Your Academic Survival is nearly gone, alice."));
    }

    @Test
    void whenSeveralStatsAreLowTheLowestOneIsTheWarning() {
        play(3, 25, 10, 20, WeatherCondition.CLOUDY);

        interactor.lookAround();

        assertTrue(presenter.note.getText().startsWith("You are fraying at the edges"));
    }

    @Test
    void oneAboveTheLineIsNotAWarning() {
        play(2, 31, 31, 60, WeatherCondition.CLOUDY);

        interactor.lookAround();

        assertFalse(presenter.note.isWorried());
    }

    @Test
    void nearTheEndOfTheWeekTheDonRemindsThePlayerOfThePassMark() {
        play(6, 80, 80, 55, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertTrue(presenter.note.isWorried());
        assertEquals("You have 2 days left and your Academic Survival is at 55."
                + " You need 60 by the end of Day 7, alice. Go and study.", presenter.note.getText());

        play(7, 80, 80, 59, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertTrue(presenter.note.getText().startsWith("This is your last day and your Academic Survival is at 59."));
    }

    @Test
    void thePassMarkIsNotMentionedEarlyInTheWeekOrOnceItIsReached() {
        play(5, 80, 80, 55, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertFalse(presenter.note.isWorried());

        play(6, 80, 80, 60, WeatherCondition.CLOUDY);
        interactor.lookAround();
        assertFalse(presenter.note.isWorried());
    }

    @Test
    void lookingAroundNeverChangesTheGame() {
        play(3, 30, 80, 70, WeatherCondition.RAIN);
        UUID runId = gameStateDataAccess.gameState.getRunId();

        interactor.lookAround();

        GameState game = gameStateDataAccess.gameState;
        assertEquals(runId, game.getRunId());
        assertEquals(3, game.getDay());
        assertEquals(30, game.getPlayer().getEnergy());
        assertEquals(3, game.getRemainingTimeBlocks());
        assertTrue(game.getEventLog().isEmpty());
    }
}
