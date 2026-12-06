package use_case.study_spot;

import entity.Buff;
import entity.GameState;
import entity.GameStatus;
import entity.Player;
import entity.Weather;
import entity.WeatherCondition;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.GameStateDataAccessInterface;

import static org.junit.jupiter.api.Assertions.*;

class StudySpotInteractorTest {

    private static class FakeGameState
            implements GameStateDataAccessInterface {

        private GameState game;

        @Override
        public void saveGameState(GameState gameState) {
            game = gameState;
        }

        @Override
        public GameState getGameState() {
            return game;
        }
    }

    private static class FakePresenter
            implements StudySpotOutputBoundary {

        private StudySpotOutputData success;
        private String error;
        private Boolean available;
        private boolean raceOpened;
        private boolean backAtGame;

        @Override
        public void prepareAvailabilityView(boolean atRobarts) {
            available = atRobarts;
        }

        @Override
        public void prepareRaceView() {
            raceOpened = true;
        }

        @Override
        public void prepareGameView() {
            backAtGame = true;
        }

        @Override
        public void prepareSuccessView(StudySpotOutputData output) {
            success = output;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }

    private FakeGameState gameState;
    private FakePresenter presenter;
    private StudySpotInteractor interactor;

    @BeforeEach
    void setUp() {
        gameState = new FakeGameState();

        gameState.game = new GameState(
                1,
                new Player(80, 80, 50, 50),
                "robarts"
        );

        presenter = new FakePresenter();

        interactor = new StudySpotInteractor(
                gameState, presenter, null
        );
    }

    private void play(long reactionTime, boolean earlyClick) {
        interactor.execute(
                new StudySpotInputData(reactionTime, earlyClick)
        );
    }

    @Test
    void greatReactionIncreasesAcademicAndSanity() {
        play(250, false);

        assertEquals(60, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(85, gameState.game.getPlayer().getSanity());
        assertEquals(80, gameState.game.getPlayer().getEnergy());
        assertNotNull(presenter.success);
        assertNull(presenter.error);
    }

    @Test
    void okReactionIncreasesAcademic() {
        play(400, false);

        assertEquals(55, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(80, gameState.game.getPlayer().getSanity());
    }

    @Test
    void slowReactionReducesEnergyAndSanity() {
        play(600, false);

        assertEquals(70, gameState.game.getPlayer().getEnergy());
        assertEquals(70, gameState.game.getPlayer().getSanity());
        assertEquals(50, gameState.game.getPlayer().getAcademicSurvival());
    }

    @Test
    void earlyClickIsPenalized() {
        play(100, true);

        assertEquals(70, gameState.game.getPlayer().getEnergy());
        assertEquals(70, gameState.game.getPlayer().getSanity());
        assertEquals(50, gameState.game.getPlayer().getAcademicSurvival());
    }

    @Test
    void earplugsIncreaseGreatThreshold() {
        gameState.game.addBuff(new Buff("study_spot", -0.2));

        play(350, false);

        assertEquals(60, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(85, gameState.game.getPlayer().getSanity());
    }

    @Test
    void earplugsIncreaseOkThreshold() {
        gameState.game.addBuff(new Buff("study_spot", -0.2));

        play(600, false);

        assertEquals(55, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(80, gameState.game.getPlayer().getEnergy());
    }

    @Test
    void earplugsOnlyLastForOneRace() {
        gameState.game.addBuff(new Buff("study_spot", -0.2));

        play(350, false);

        assertTrue(gameState.game.getActiveBuffs().isEmpty());
        assertEquals(60, gameState.game.getPlayer().getAcademicSurvival());

        play(350, false);

        assertEquals(65, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(85, gameState.game.getPlayer().getSanity());
    }

    @Test
    void raceConsumesOneTimeBlock() {
        int before = gameState.game.getRemainingTimeBlocks();

        play(250, false);

        assertEquals(before - 1,
                gameState.game.getRemainingTimeBlocks());
    }

    @Test
    void raceCannotBePlayedOutsideRobarts() {
        gameState.game = new GameState(
                1,
                new Player(80, 80, 50, 50),
                "residence"
        );

        int before = gameState.game.getRemainingTimeBlocks();

        play(250, false);

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertEquals(before, gameState.game.getRemainingTimeBlocks());
        assertEquals(50, gameState.game.getPlayer().getAcademicSurvival());
    }

    @Test
    void rainIncreasesRaceDifficulty() {
        gameState.game.setForecast(
                List.of(Weather.of(WeatherCondition.RAIN, 5, 10))
        );

        play(280, false);

        assertEquals(55, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(80, gameState.game.getPlayer().getSanity());
        assertEquals(80, gameState.game.getPlayer().getEnergy());
    }

    @Test
    void rainIncreasesMissEnergyPenalty() {
        gameState.game.setForecast(
                List.of(Weather.of(WeatherCondition.RAIN, 5, 10))
        );

        play(600, false);

        assertEquals(68, gameState.game.getPlayer().getEnergy());
        assertEquals(70, gameState.game.getPlayer().getSanity());
        assertEquals(50, gameState.game.getPlayer().getAcademicSurvival());
    }

    @Test
    void snowIncreasesEarlyClickEnergyPenalty() {
        gameState.game.setForecast(
                List.of(Weather.of(WeatherCondition.SNOW, -5, 0))
        );

        play(100, true);

        assertEquals(65, gameState.game.getPlayer().getEnergy());
        assertEquals(70, gameState.game.getPlayer().getSanity());
        assertEquals(50, gameState.game.getPlayer().getAcademicSurvival());
    }

    @Test
    void earplugsReduceWeatherDifficultyForOneRace() {
        gameState.game.setForecast(
                List.of(Weather.of(WeatherCondition.RAIN, 5, 10))
        );

        gameState.game.addBuff(new Buff("study_spot", -0.2));

        play(300, false);

        assertEquals(60, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(85, gameState.game.getPlayer().getSanity());
        assertTrue(gameState.game.getActiveBuffs().isEmpty());

        play(300, false);

        assertEquals(65, gameState.game.getPlayer().getAcademicSurvival());
        assertEquals(85, gameState.game.getPlayer().getSanity());
    }

    @Test
    void theRaceIsOnlyOfferedAtRobarts() {
        interactor.lookAround();
        assertTrue(presenter.available);

        gameState.game = new GameState(1, new Player(80, 80, 50, 50), "residence");
        interactor.lookAround();
        assertFalse(presenter.available);

        gameState.game = null;
        interactor.lookAround();
        assertFalse(presenter.available);
    }

    @Test
    void startingOpensTheRaceScreenWithoutChangingTheGame() {
        interactor.start();

        assertTrue(presenter.raceOpened);
        assertEquals(3, gameState.game.getRemainingTimeBlocks());
    }

    @Test
    void startingIsRefusedAwayFromRobarts() {
        gameState.game = new GameState(1, new Player(80, 80, 50, 50), "residence");

        interactor.start();

        assertFalse(presenter.raceOpened);
        assertEquals("You must be at Robarts to play.", presenter.error);
    }

    @Test
    void leavingGoesBackToTheGameScreen() {
        interactor.leave();

        assertTrue(presenter.backAtGame);
    }

    @Test
    void theThirdRaceOfTheDayEndsTheDay() {
        play(250, false);
        play(250, false);
        assertFalse(presenter.success.isDayEnded());

        play(250, false);

        assertTrue(presenter.success.isDayEnded());
        assertEquals(2, presenter.success.getDay());
    }

    @Test
    void aMissThatEmptiesSanityLosesTheGame() {
        gameState.game = new GameState(1, new Player(80, 10, 50, 50), "robarts");

        play(900, false);

        assertEquals(GameStatus.LOST, presenter.success.getStatus());
    }
}
