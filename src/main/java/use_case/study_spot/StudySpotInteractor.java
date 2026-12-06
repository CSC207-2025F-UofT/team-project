package use_case.study_spot;

import entity.GameState;
import entity.GameStatus;
import entity.Outcome;
import entity.Player;
import entity.StatEffects;
import entity.Weather;
import use_case.AutoSave;
import use_case.GamePersistenceException;
import use_case.GameStateDataAccessInterface;

/**
 * The rules for the Race for a Robarts Seat (Story 12).
 *
 * The screen times the click and this class judges it, the same split
 * as the midterm: a quick click is Great, a slower one is OK, and a slow
 * or early one is a Miss. Bad weather makes the two limits tighter and
 * Earplugs loosen them again for one race.
 */
public class StudySpotInteractor implements StudySpotInputBoundary {

    /** Robarts' id in locations.json. */
    public static final String ROBARTS_ID = "robarts";
    /** The name this challenge goes by when asking GameState how hard today is. */
    public static final String CHALLENGE_KIND = "study_spot";

    /** The slowest click, in milliseconds, that is still Great or OK on a normal day. */
    private static final int GREAT_THRESHOLD = 300;
    private static final int OK_THRESHOLD = 500;

    private final GameStateDataAccessInterface gameStateDataAccess;
    private final StudySpotOutputBoundary presenter;
    private final AutoSave autoSave;

    public StudySpotInteractor(GameStateDataAccessInterface gameStateDataAccess, StudySpotOutputBoundary presenter, AutoSave autoSave){
        this.gameStateDataAccess = gameStateDataAccess;
        this.presenter = presenter;
        this.autoSave = autoSave;
    }

    @Override
    public void lookAround() {
        presenter.prepareAvailabilityView(findProblem(gameStateDataAccess.getGameState()) == null);
    }

    @Override
    public void start() {
        String problem = findProblem(gameStateDataAccess.getGameState());
        if (problem != null) {
            presenter.prepareFailView(problem);
            return;
        }
        presenter.prepareRaceView();
    }

    @Override
    public void leave() {
        presenter.prepareGameView();
    }

    /** Why there is no race for this game right now, or null if there is one. */
    private String findProblem(GameState game) {
        if (game == null) {
            return "Start a new game first.";
        }
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            return "This game is over.";
        }
        if (!ROBARTS_ID.equals(game.getCurrentLocationId())) {
            return "You must be at Robarts to play.";
        }
        return null;
    }

    @Override
    public void execute(StudySpotInputData inputData) {

        GameState game = gameStateDataAccess.getGameState();

        String problem = findProblem(game);
        if (problem != null) {
            presenter.prepareFailView(problem);
            return;
        }

        long reactionTime = inputData.getReactionTime();

        double difficulty = game.effectiveDifficulty(CHALLENGE_KIND);

        Weather weather = game.getWeatherToday();

        double energyMultiplier = weather == null
                ? 1.0
                : weather.getEnergyLossMultiplier();

        int energyPenalty = (int) Math.round(10 * energyMultiplier);

        String result;
        String message;
        StatEffects effects;

        if (inputData.isEarlyClick() || reactionTime < 0) {
            result = "Miss";
            message = "You clicked too early!";
            effects = new StatEffects(-energyPenalty, -10, 0, 0);
        } else if (reactionTime <= GREAT_THRESHOLD /difficulty) {
            result = "Great";
            message = "Great! You found an excellent study spot.";
            effects = new StatEffects(0, 5, 10, 0);
        } else if (reactionTime <= OK_THRESHOLD / difficulty) {
            result = "OK";
            message = "You managed to find a study spot.";
            effects = new StatEffects(0, 0, 5, 0);
        } else {
            result = "Miss";
            message = "Too slow! Someone else took the seat.";
            effects = new StatEffects(-energyPenalty, -10, 0, 0);
        }

        game.consumeBuffs(CHALLENGE_KIND);

        int previousDay = game.getDay();

        Outcome outcome = new Outcome.Builder()
                .effects(effects)
                .timeBlocksUsed(1)
                .message(message)
                .build();

        GameStatus status = game.apply(outcome);
        gameStateDataAccess.saveGameState(game);

        boolean dayEnded = game.getDay() != previousDay;
        boolean gameFinished = status != GameStatus.IN_PROGRESS;
        String autoSaveError = null;

        if ((dayEnded || gameFinished) && autoSave != null) {
            try {
                autoSave.save(game);
            } catch (GamePersistenceException e) {
                autoSaveError = "Autosave failed. Please save manually.";
            }
        }

        Player player = game.getPlayer();

        presenter.prepareSuccessView(
                new StudySpotOutputData(
                        result,
                        message,
                        reactionTime,
                        player.getEnergy(),
                        player.getSanity(),
                        player.getAcademicSurvival(),
                        player.getMoney(), game.getDay(),
                        game.getRemainingTimeBlocks(),
                        dayEnded,
                        status));
        if (autoSaveError != null) {
            presenter.prepareFailView(autoSaveError);
        }
    }
}
