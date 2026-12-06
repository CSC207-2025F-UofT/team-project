package use_case.midterm;

import entity.GameState;
import entity.GameStatus;
import entity.Midterm;
import entity.Outcome;
import entity.Player;
import use_case.AutoSave;
import use_case.GamePersistenceException;
import use_case.GameStateDataAccessInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The rules for sitting the Midterm from Hell (Story 13).
 *
 * The midterm is held at the Exam Centre, which is only open on Days 3
 * and 6, and it can be sat once on each of those days.
 *
 * Sitting down (start) only picks the words and how long they stay on
 * screen. Handing the paper in (submit) is the part that changes the
 * game: the score is turned into one Outcome and handed to
 * GameState.apply(), which is the one place where stats change and
 * where the time block is used up.
 *
 * The screen runs the countdown and this class does the marking, the
 * same split as the Robarts race in Story 12.
 */
public class MidtermInteractor implements MidtermInputBoundary {

    /** The Exam Centre's id in locations.json. */
    public static final String EXAM_CENTRE_ID = "exam_hall";

    /** What the transcript shows as the source of a midterm result. */
    public static final String OUTCOME_SOURCE = "midterm";

    private final GameStateDataAccessInterface gameStateDataAccess;
    private final MidtermWordDataAccessInterface wordDataAccess;
    private final MidtermOutputBoundary presenter;
    private final AutoSave autoSave;
    private final Random random;

    /**
     * @param autoSave saves the game when the midterm ends the day or the game; may be null in tests
     * @param random   picks the words; tests pass one with a fixed seed
     */
    public MidtermInteractor(GameStateDataAccessInterface gameStateDataAccess,
                             MidtermWordDataAccessInterface wordDataAccess,
                             MidtermOutputBoundary presenter, AutoSave autoSave, Random random) {
        this.gameStateDataAccess = gameStateDataAccess;
        this.wordDataAccess = wordDataAccess;
        this.presenter = presenter;
        this.autoSave = autoSave;
        this.random = random;
    }

    @Override
    public void lookAround() {
        GameState gameState = gameStateDataAccess.getGameState();

        // With no game, or a game that is over, there is no midterm to sit.
        boolean atExamCentre = gameState != null
                && gameState.getStatus() == GameStatus.IN_PROGRESS
                && EXAM_CENTRE_ID.equals(gameState.getCurrentLocationId());
        boolean alreadySat = atExamCentre && gameState.hasSatMidtermToday();

        presenter.prepareAvailabilityView(new MidtermAvailabilityOutputData(atExamCentre, alreadySat));
    }

    @Override
    public void start() {
        GameState gameState = gameStateDataAccess.getGameState();
        String problem = findProblem(gameState);
        if (problem != null) {
            presenter.prepareFailView(problem);
            return;
        }

        List<String> allWords = wordDataAccess.getWords();
        if (allWords.size() < Midterm.WORD_COUNT) {
            presenter.prepareFailView("The exam papers have gone missing. Come back later.");
            return;
        }

        // Shuffle a copy of the whole list and take the first eight, so
        // no word can be on the paper twice.
        List<String> shuffled = new ArrayList<String>(allWords);
        Collections.shuffle(shuffled, random);
        List<String> words = new ArrayList<String>();
        for (int i = 0; i < Midterm.WORD_COUNT; i++) {
            words.add(shuffled.get(i));
        }

        // Bad weather makes every challenge harder. Here that means less
        // time to memorise the words.
        double difficulty = gameState.effectiveDifficulty(Midterm.CHALLENGE_KIND);
        int seconds = Midterm.secondsToMemorize(difficulty);

        // A Cheat Sheet keeps the first two words on screen while answering.
        List<String> cheatSheetWords = new ArrayList<String>();
        if (gameState.getInventory().contains(Midterm.CHEAT_SHEET_ID)) {
            for (int i = 0; i < Midterm.CHEAT_SHEET_WORDS; i++) {
                cheatSheetWords.add(words.get(i));
            }
        }

        presenter.prepareMemorizeView(new StartMidtermOutputData(words, seconds, cheatSheetWords));
    }

    @Override
    public void submit(SubmitMidtermInputData inputData) {
        GameState gameState = gameStateDataAccess.getGameState();
        String problem = findProblem(gameState);
        if (problem != null) {
            presenter.prepareFailView(problem);
            return;
        }

        if (inputData.getWords().size() != Midterm.WORD_COUNT) {
            presenter.prepareFailView("That is not the paper you were given.");
            return;
        }

        Midterm midterm = new Midterm(inputData.getWords());
        int score = midterm.countRecalled(inputData.getAnswers());
        List<String> missedWords = midterm.getMissedWords(inputData.getAnswers());

        // The Cheat Sheet only works once: it is taken away on the way out.
        boolean usedCheatSheet = gameState.getInventory().contains(Midterm.CHEAT_SHEET_ID);
        String message = describeResult(score, usedCheatSheet);

        Outcome.Builder builder = new Outcome.Builder()
                .effects(Midterm.effectsFor(score))
                .timeBlocksUsed(1)
                .message(message)
                .source(OUTCOME_SOURCE);
        if (usedCheatSheet) {
            builder.loseItem(Midterm.CHEAT_SHEET_ID);
        }

        // Remember the sitting before applying the outcome. If this was
        // the day's last time block, apply() moves on to the next day,
        // and the midterm has to count for the day it was sat on.
        int previousDay = gameState.getDay();
        gameState.markMidtermSat();

        // This is where the game actually changes.
        GameStatus status = gameState.apply(builder.build());
        gameStateDataAccess.saveGameState(gameState);

        // Autosave whenever the day moved on or the game just finished,
        // the same as after a conversation.
        boolean dayEnded = gameState.getDay() != previousDay;
        boolean gameFinished = status != GameStatus.IN_PROGRESS;

        String autoSaveError = null;
        if ((dayEnded || gameFinished) && autoSave != null) {
            try {
                autoSave.save(gameState);
            } catch (GamePersistenceException e) {
                autoSaveError = "Autosave failed. Please save manually.";
            }
        }

        Player player = gameState.getPlayer();
        presenter.prepareResultView(new MidtermResultOutputData(
                score,
                Midterm.WORD_COUNT,
                missedWords,
                message,
                player.getEnergy(),
                player.getSanity(),
                player.getAcademicSurvival(),
                player.getMoney(),
                gameState.getDay(),
                gameState.getRemainingTimeBlocks(),
                status,
                dayEnded));

        if (autoSaveError != null) {
            presenter.prepareFailView(autoSaveError);
        }
    }

    @Override
    public void leave() {
        presenter.prepareGameView();
    }

    /**
     * Checks everything that has to be true to sit a midterm right now.
     *
     * @return a message for the player if they cannot sit it, or null if
     *         everything is fine
     */
    private String findProblem(GameState gameState) {
        if (gameState == null) {
            return "Start a new game before sitting a midterm.";
        }
        if (gameState.getStatus() == GameStatus.LOST || gameState.getStatus() == GameStatus.WON) {
            return "This game is over. Start a new game to keep playing.";
        }
        if (!EXAM_CENTRE_ID.equals(gameState.getCurrentLocationId())) {
            return "The midterm is held at the Exam Centre. You will have to walk there.";
        }
        if (gameState.hasSatMidtermToday()) {
            return "You have already sat today's midterm.";
        }
        // The midterm costs one time block, so there has to be one left.
        if (gameState.getRemainingTimeBlocks() <= 0) {
            return "You have no time left today. End the day to rest.";
        }
        return null;
    }

    /** One or two sentences about how it went. This is also what the transcript shows. */
    private String describeResult(int score, boolean usedCheatSheet) {
        String message = "You sat the Midterm from Hell and remembered " + score
                + " of the " + Midterm.WORD_COUNT + " words.";
        if (score >= Midterm.GREAT_SCORE) {
            message = message + " The invigilator looks almost disappointed.";
        } else if (score >= Midterm.PASS_SCORE) {
            message = message + " Not pretty, but it is a pass.";
        } else {
            message = message + " You stared at the page until time was called.";
        }
        if (usedCheatSheet) {
            message = message + " Your Cheat Sheet was confiscated on the way out.";
        }
        return message;
    }
}
