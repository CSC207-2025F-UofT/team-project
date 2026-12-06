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

public class StudySpotInteractor implements StudySpotInputBoundary {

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
    public void execute(StudySpotInputData inputData) {

        GameState game = gameStateDataAccess.getGameState();

        if (game == null) {
            presenter.prepareFailView("Start a new game first.");
            return;
        }

        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            presenter.prepareFailView("This game is over.");
            return;
        }

        if (!"robarts".equals(game.getCurrentLocationId())) {
            presenter.prepareFailView("You must be at Robarts to play.");
            return;
        }

        long reactionTime = inputData.getReactionTime();

        double difficulty = game.effectiveDifficulty("study_spot");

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

        game.consumeBuffs("study_spot");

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
                        game.getCurrentLocationId(),
                        status));
        if (autoSaveError != null) {
            presenter.prepareFailView(autoSaveError);
        }
    }
}
