package use_case.midterm;

import entity.GameState;
import entity.GameStatus;
import entity.Midterm;
import entity.Outcome;
import entity.Player;
import entity.StatEffects;
import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.AutoSave;
import use_case.GamePersistenceException;
import use_case.GameStateDataAccessInterface;
import use_case.SaveGameDataAccessInterface;
import use_case.SavedGameSummary;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MidtermInteractorTest {

    /** Fake game store: holds whatever game the test gives it. */
    private static class FakeGameStateDataAccess implements GameStateDataAccessInterface {
        private GameState gameState;
        private int timesSaved = 0;

        @Override
        public void saveGameState(GameState gameState) {
            this.gameState = gameState;
            timesSaved = timesSaved + 1;
        }

        @Override
        public GameState getGameState() {
            return gameState;
        }
    }

    /** Fake save file: counts the autosaves, and can be told to fail. */
    private static class FakeSaveDao implements SaveGameDataAccessInterface {
        private int saveCount = 0;
        private boolean failing = false;

        @Override
        public void save(String username, GameState game, String name) throws GamePersistenceException {
            if (failing) {
                throw new GamePersistenceException("The disk is full", new RuntimeException());
            }
            saveCount = saveCount + 1;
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
            return new ArrayList<SavedGameSummary>();
        }

        @Override
        public boolean delete(String username, UUID runId) {
            return false;
        }
    }

    /** Fake word list: hands out whatever words the test puts in it. */
    private static class FakeWordDataAccess implements MidtermWordDataAccessInterface {
        private final List<String> words = new ArrayList<String>();

        @Override
        public List<String> getWords() {
            return new ArrayList<String>(words);
        }
    }

    /** Fake presenter: remembers the last thing it was asked to show. */
    private static class FakePresenter implements MidtermOutputBoundary {
        private MidtermAvailabilityOutputData availability;
        private StartMidtermOutputData paper;
        private MidtermResultOutputData result;
        private String errorMessage;
        private boolean wentBackToGame = false;

        @Override
        public void prepareAvailabilityView(MidtermAvailabilityOutputData outputData) {
            availability = outputData;
        }

        @Override
        public void prepareMemorizeView(StartMidtermOutputData outputData) {
            paper = outputData;
        }

        @Override
        public void prepareResultView(MidtermResultOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        @Override
        public void prepareGameView() {
            wentBackToGame = true;
        }
    }

    private FakeGameStateDataAccess gameStateDataAccess;
    private FakeWordDataAccess wordDataAccess;
    private FakeSaveDao saveDao;
    private FakePresenter presenter;
    private MidtermInteractor interactor;

    /** Day 3, at the Exam Centre, with the stats of a new game. */
    @BeforeEach
    void setUp() {
        gameStateDataAccess = new FakeGameStateDataAccess();
        gameStateDataAccess.gameState = new GameState(3, Player.createNew(), "exam_hall");

        // Twelve words, so a paper of eight is a real pick.
        wordDataAccess = new FakeWordDataAccess();
        String[] words = {"one", "two", "three", "four", "five", "six",
                "seven", "eight", "nine", "ten", "eleven", "twelve"};
        for (int i = 0; i < words.length; i++) {
            wordDataAccess.words.add(words[i]);
        }

        saveDao = new FakeSaveDao();
        AutoSave autoSave = new AutoSave(saveDao, new Supplier<String>() {
            @Override
            public String get() {
                return "testUser";
            }
        });

        presenter = new FakePresenter();
        interactor = new MidtermInteractor(gameStateDataAccess, wordDataAccess, presenter,
                autoSave, new Random(1));
    }

    private GameState game() {
        return gameStateDataAccess.gameState;
    }

    /** Sits down and hands the paper back with the first so-many words right. */
    private void sitAndGetRight(int howMany) {
        interactor.start();
        List<String> words = presenter.paper.getWords();
        List<String> answers = new ArrayList<String>();
        for (int i = 0; i < howMany; i++) {
            answers.add(words.get(i));
        }
        interactor.submit(new SubmitMidtermInputData(words, answers));
    }

    // ---------- lookAround ----------

    @Test
    void thereIsAMidtermToSitAtTheExamCentre() {
        interactor.lookAround();

        assertTrue(presenter.availability.isAtExamCentre());
        assertFalse(presenter.availability.isAlreadySat());
    }

    @Test
    void thereIsNoMidtermAnywhereElse() {
        gameStateDataAccess.gameState = new GameState(3, Player.createNew(), "robarts");

        interactor.lookAround();

        assertFalse(presenter.availability.isAtExamCentre());
    }

    @Test
    void thereIsNoMidtermWithoutAGame() {
        gameStateDataAccess.gameState = null;

        interactor.lookAround();

        assertFalse(presenter.availability.isAtExamCentre());
        assertFalse(presenter.availability.isAlreadySat());
    }

    @Test
    void thereIsNoMidtermOnceTheGameIsOver() {
        game().apply(new Outcome.Builder().effects(new StatEffects(-100, 0, 0, 0)).build());

        interactor.lookAround();

        assertFalse(presenter.availability.isAtExamCentre());
    }

    @Test
    void lookingAroundAfterSittingSaysItIsAlreadyDone() {
        sitAndGetRight(5);

        interactor.lookAround();

        assertTrue(presenter.availability.isAtExamCentre());
        assertTrue(presenter.availability.isAlreadySat());
    }

    // ---------- start ----------

    @Test
    void sittingDownHandsOutEightDifferentWordsFromTheList() {
        interactor.start();

        List<String> words = presenter.paper.getWords();
        assertEquals(Midterm.WORD_COUNT, words.size());
        for (int i = 0; i < words.size(); i++) {
            assertTrue(wordDataAccess.words.contains(words.get(i)));
            // No word shows up again later in the paper.
            for (int j = i + 1; j < words.size(); j++) {
                assertFalse(words.get(i).equals(words.get(j)));
            }
        }
    }

    @Test
    void theSameSeedPicksTheSamePaper() {
        interactor.start();
        List<String> first = presenter.paper.getWords();

        MidtermInteractor again = new MidtermInteractor(gameStateDataAccess, wordDataAccess,
                presenter, null, new Random(1));
        again.start();

        assertEquals(first, presenter.paper.getWords());
    }

    @Test
    void sittingDownChangesNothingInTheGame() {
        interactor.start();

        assertEquals(3, game().getRemainingTimeBlocks());
        assertEquals(Player.START_ACADEMIC, game().getPlayer().getAcademicSurvival());
        assertFalse(game().hasSatMidtermToday());
        assertEquals(0, gameStateDataAccess.timesSaved);
    }

    @Test
    void withNoWeatherThereAreFifteenSecondsToMemorize() {
        interactor.start();

        assertEquals(15, presenter.paper.getSecondsToMemorize());
    }

    @Test
    void snowGivesLessTimeToMemorize() {
        List<Weather> forecast = new ArrayList<Weather>();
        for (int i = 0; i < GameState.TOTAL_DAYS; i++) {
            forecast.add(Weather.of(WeatherCondition.SNOW, -5, 0));
        }
        game().setForecast(forecast);

        interactor.start();

        assertEquals(12, presenter.paper.getSecondsToMemorize());
    }

    @Test
    void aClearDayGivesALittleMoreTime() {
        List<Weather> forecast = new ArrayList<Weather>();
        for (int i = 0; i < GameState.TOTAL_DAYS; i++) {
            forecast.add(Weather.of(WeatherCondition.CLEAR, 5, 10));
        }
        game().setForecast(forecast);

        interactor.start();

        assertEquals(17, presenter.paper.getSecondsToMemorize());
    }

    @Test
    void withoutACheatSheetNoWordsStayOnScreen() {
        interactor.start();

        assertTrue(presenter.paper.getCheatSheetWords().isEmpty());
    }

    @Test
    void aCheatSheetKeepsTheFirstTwoWordsOnScreen() {
        game().getInventory().add(Midterm.CHEAT_SHEET_ID);

        interactor.start();

        List<String> kept = presenter.paper.getCheatSheetWords();
        assertEquals(2, kept.size());
        assertEquals(presenter.paper.getWords().get(0), kept.get(0));
        assertEquals(presenter.paper.getWords().get(1), kept.get(1));
        // It is only taken away when the paper is handed in.
        assertTrue(game().getInventory().contains(Midterm.CHEAT_SHEET_ID));
    }

    @Test
    void cannotSitWithoutAGame() {
        gameStateDataAccess.gameState = null;

        interactor.start();

        assertEquals("Start a new game before sitting a midterm.", presenter.errorMessage);
        assertNull(presenter.paper);
    }

    @Test
    void cannotSitOnceTheGameIsOver() {
        game().apply(new Outcome.Builder().effects(new StatEffects(-100, 0, 0, 0)).build());

        interactor.start();

        assertEquals("This game is over. Start a new game to keep playing.", presenter.errorMessage);
        assertNull(presenter.paper);
    }

    @Test
    void cannotSitAwayFromTheExamCentre() {
        gameStateDataAccess.gameState = new GameState(3, Player.createNew(), "bahen");

        interactor.start();

        assertEquals("The midterm is held at the Exam Centre. You will have to walk there.",
                presenter.errorMessage);
        assertNull(presenter.paper);
    }

    @Test
    void cannotSitTheSameDaysMidtermTwice() {
        sitAndGetRight(8);
        presenter.paper = null;

        interactor.start();

        assertEquals("You have already sat today's midterm.", presenter.errorMessage);
        assertNull(presenter.paper);
    }

    @Test
    void cannotSitWithNoTimeLeft() {
        gameStateDataAccess.gameState = new GameState(UUID.randomUUID(), 3, Player.createNew(),
                "exam_hall", GameStatus.IN_PROGRESS, 0);

        interactor.start();

        assertEquals("You have no time left today. End the day to rest.", presenter.errorMessage);
        assertNull(presenter.paper);
    }

    @Test
    void cannotSitIfThereAreNotEnoughWords() {
        wordDataAccess.words.clear();
        wordDataAccess.words.add("only");
        wordDataAccess.words.add("two");

        interactor.start();

        assertEquals("The exam papers have gone missing. Come back later.", presenter.errorMessage);
        assertNull(presenter.paper);
    }

    // ---------- submit ----------

    @Test
    void aGreatResultRaisesAcademicSurvivalAndSanity() {
        game().getPlayer().applyEffects(new StatEffects(0, -20, 0, 0));

        sitAndGetRight(7);

        assertEquals(7, presenter.result.getScore());
        assertEquals(8, presenter.result.getWordCount());
        assertEquals(Player.START_ACADEMIC + 15, game().getPlayer().getAcademicSurvival());
        assertEquals(85, game().getPlayer().getSanity());
        assertEquals(Player.START_ACADEMIC + 15, presenter.result.getAcademicSurvival());
        assertEquals(85, presenter.result.getSanity());
    }

    @Test
    void aPassRaisesAcademicSurvivalALittle() {
        sitAndGetRight(4);

        assertEquals(Player.START_ACADEMIC + 5, game().getPlayer().getAcademicSurvival());
        assertEquals(Player.START_SANITY, game().getPlayer().getSanity());
    }

    @Test
    void aFailLowersAcademicSurvivalAndSanity() {
        sitAndGetRight(3);

        assertEquals(Player.START_ACADEMIC - 10, game().getPlayer().getAcademicSurvival());
        assertEquals(Player.START_SANITY - 10, game().getPlayer().getSanity());
    }

    @Test
    void theMidtermUsesOneTimeBlock() {
        sitAndGetRight(5);

        assertEquals(2, game().getRemainingTimeBlocks());
        assertEquals(2, presenter.result.getRemainingTimeBlocks());
        assertFalse(presenter.result.isDayEnded());
    }

    @Test
    void theMidtermIsMarkedAsSatAndTheGameIsStored() {
        sitAndGetRight(5);

        assertTrue(game().hasSatMidtermToday());
        assertEquals(1, gameStateDataAccess.timesSaved);
    }

    @Test
    void theResultListsTheWordsThatWereMissed() {
        sitAndGetRight(6);

        List<String> words = presenter.paper.getWords();
        List<String> missed = presenter.result.getMissedWords();
        assertEquals(2, missed.size());
        assertEquals(words.get(6), missed.get(0));
        assertEquals(words.get(7), missed.get(1));
    }

    @Test
    void answersAreMarkedWhateverTheirOrderOrCapitals() {
        interactor.start();
        List<String> words = presenter.paper.getWords();
        List<String> answers = new ArrayList<String>();
        for (int i = words.size() - 1; i >= 0; i--) {
            answers.add(words.get(i).toUpperCase());
        }

        interactor.submit(new SubmitMidtermInputData(words, answers));

        assertEquals(8, presenter.result.getScore());
    }

    @Test
    void theMessageSaysHowManyWordsWereRemembered() {
        sitAndGetRight(5);

        assertEquals("You sat the Midterm from Hell and remembered 5 of the 8 words."
                + " Not pretty, but it is a pass.", presenter.result.getMessage());
    }

    @Test
    void theResultGoesIntoTheTranscriptAsAMidtermEvent() {
        sitAndGetRight(8);

        assertEquals(1, game().getEventLog().size());
        assertEquals("midterm", game().getEventLog().get(0).source());
        assertEquals(3, game().getEventLog().get(0).day());
        assertEquals(presenter.result.getMessage(), game().getEventLog().get(0).message());
    }

    @Test
    void theCheatSheetIsTakenAwayWhenThePaperIsHandedIn() {
        game().getInventory().add(Midterm.CHEAT_SHEET_ID);
        game().getInventory().add("coffee");

        sitAndGetRight(8);

        assertFalse(game().getInventory().contains(Midterm.CHEAT_SHEET_ID));
        assertTrue(game().getInventory().contains("coffee"));
        assertTrue(presenter.result.getMessage().endsWith("Your Cheat Sheet was confiscated on the way out."));
    }

    @Test
    void withoutACheatSheetTheMessageDoesNotMentionOne() {
        sitAndGetRight(8);

        assertFalse(presenter.result.getMessage().contains("Cheat Sheet"));
    }

    @Test
    void aMidtermWithTheLastTimeBlockEndsTheDay() {
        gameStateDataAccess.gameState = new GameState(UUID.randomUUID(), 3, Player.createNew(),
                "exam_hall", GameStatus.IN_PROGRESS, 1);

        sitAndGetRight(5);

        assertTrue(presenter.result.isDayEnded());
        assertEquals(4, game().getDay());
        assertEquals(4, presenter.result.getDay());
        assertEquals(GameState.TIME_BLOCK_PER_DAY, presenter.result.getRemainingTimeBlocks());
        // The sitting counts for Day 3, so Day 4 starts with nothing sat.
        assertEquals(3, game().getMidtermSatOnDay());
        assertFalse(game().hasSatMidtermToday());
        assertEquals(1, saveDao.saveCount);
    }

    @Test
    void aMidtermInTheMiddleOfTheDayDoesNotAutosave() {
        sitAndGetRight(5);

        assertEquals(0, saveDao.saveCount);
    }

    @Test
    void failingWithLowSanityLosesTheGameAndAutosaves() {
        gameStateDataAccess.gameState = new GameState(3, new Player(100, 10, 50, 50), "exam_hall");

        sitAndGetRight(0);

        assertEquals(GameStatus.LOST, game().getStatus());
        assertEquals(GameStatus.LOST, presenter.result.getStatus());
        assertTrue(presenter.result.isGameOver());
        assertEquals(0, presenter.result.getSanity());
        assertEquals(1, saveDao.saveCount);
    }

    @Test
    void aFailedAutosaveIsReportedAfterTheResult() {
        gameStateDataAccess.gameState = new GameState(UUID.randomUUID(), 3, Player.createNew(),
                "exam_hall", GameStatus.IN_PROGRESS, 1);
        saveDao.failing = true;

        sitAndGetRight(5);

        // The midterm still counted; only the save did not happen.
        assertNotNull(presenter.result);
        assertEquals(Player.START_ACADEMIC + 5, game().getPlayer().getAcademicSurvival());
        assertEquals("Autosave failed. Please save manually.", presenter.errorMessage);
    }

    @Test
    void theMidtermWorksWithoutAnAutosave() {
        gameStateDataAccess.gameState = new GameState(UUID.randomUUID(), 3, Player.createNew(),
                "exam_hall", GameStatus.IN_PROGRESS, 1);
        interactor = new MidtermInteractor(gameStateDataAccess, wordDataAccess, presenter,
                null, new Random(1));

        sitAndGetRight(5);

        assertTrue(presenter.result.isDayEnded());
        assertNull(presenter.errorMessage);
    }

    @Test
    void cannotHandInAPaperTwice() {
        interactor.start();
        List<String> words = presenter.paper.getWords();
        interactor.submit(new SubmitMidtermInputData(words, words));
        presenter.result = null;

        interactor.submit(new SubmitMidtermInputData(words, words));

        assertEquals("You have already sat today's midterm.", presenter.errorMessage);
        assertNull(presenter.result);
        // Only the first one counted.
        assertEquals(Player.START_ACADEMIC + 15, game().getPlayer().getAcademicSurvival());
        assertEquals(2, game().getRemainingTimeBlocks());
    }

    @Test
    void cannotHandInAPaperWithTheWrongNumberOfWords() {
        List<String> shortPaper = new ArrayList<String>();
        shortPaper.add("one");

        interactor.submit(new SubmitMidtermInputData(shortPaper, shortPaper));

        assertEquals("That is not the paper you were given.", presenter.errorMessage);
        assertNull(presenter.result);
        assertEquals(3, game().getRemainingTimeBlocks());
        assertFalse(game().hasSatMidtermToday());
    }

    @Test
    void cannotHandInWithoutAGame() {
        gameStateDataAccess.gameState = null;

        interactor.submit(new SubmitMidtermInputData(new ArrayList<String>(), new ArrayList<String>()));

        assertEquals("Start a new game before sitting a midterm.", presenter.errorMessage);
        assertNull(presenter.result);
    }

    // ---------- leave ----------

    @Test
    void leavingGoesBackToTheGameScreen() {
        interactor.leave();

        assertTrue(presenter.wentBackToGame);
    }
}
