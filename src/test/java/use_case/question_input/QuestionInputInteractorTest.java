package use_case.question_input;

import data_access.InMemoryDataAccessObject;
import entity.Answer;
import entity.Board;
import entity.Question;
import entity.RoundRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QuestionInputInteractorTest {

    private static final String QUESTION_TEXT = "Name a fruit";

    private InMemoryDataAccessObject dataAccessObject;
    private Board board;

    @BeforeEach
    void setUp() {
        dataAccessObject = new InMemoryDataAccessObject();
        dataAccessObject.setTeams("Red", "Blue");

        Question question = new Question(QUESTION_TEXT, List.of(
                new Answer("Apple", List.of(), 30),
                new Answer("Banana", List.of(), 20),
                new Answer("Orange", List.of(), 10)));
        dataAccessObject.saveQuestion(question);
        // getNextQuestion also puts the question on the board, like load question does.
        dataAccessObject.getNextQuestion();

        board = dataAccessObject.getCurrentBoard();
    }

    /**
     * Pretends log input has already logged a guess for the current question.
     * Without this the interactor treats every guess as the first one, and resets the wrong count to 0.
     */
    private void startRoundForCurrentQuestion() {
        dataAccessObject.setCurrentRoundRecord(new RoundRecord(1, QUESTION_TEXT, new ArrayList<>()));
    }

    /**
     * A presenter that remembers what it was given, so the test can check it afterwards.
     */
    private static class RecordingPresenter implements QuestionInputOutputBoundary {
        QuestionInputOutputData output = null;
        String error = null;

        @Override
        public void prepareSuccessView(QuestionInputOutputData outputData) {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @Test
    void correctGuessTest() {
        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("Banana"));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertTrue(presenter.output.getCorrectAnswer());
        assertEquals(20, presenter.output.getPointsAwarded());
        assertEquals(1, presenter.output.getPlayerAnswerIndex());
        assertEquals("Red", presenter.output.getTeamName());
        assertEquals(QUESTION_TEXT, presenter.output.getQuestionText());
        assertEquals("Banana", presenter.output.getGuess());

        // The points should go to the team that guessed.
        assertEquals(20, board.getTeam1().getScore());
        assertEquals(0, board.getTeam2().getScore());
        assertEquals(0, board.getWrongCount());
    }

    @Test
    void guessIgnoresCaseTest() {
        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("aPpLe"));

        assertTrue(presenter.output.getCorrectAnswer());
        assertEquals(30, presenter.output.getPointsAwarded());
    }

    @Test
    void wrongGuessTest() {
        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("Car"));

        assertNull(presenter.error);
        assertFalse(presenter.output.getCorrectAnswer());
        assertEquals(0, presenter.output.getPointsAwarded());
        assertEquals(-1, presenter.output.getPlayerAnswerIndex());
        assertEquals(1, board.getWrongCount());
        assertEquals(0, board.getTeam1().getScore());
    }

    @Test
    void blankGuessFailsTest() {
        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("   "));

        assertNull(presenter.output);
        assertEquals("No input", presenter.error);
    }

    @Test
    void guessAfterThreeStrikesFailsTest() {
        startRoundForCurrentQuestion();
        board.setWrongCount(3);

        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("Apple"));

        assertNull(presenter.output);
        assertEquals("3 wrong guesses reached, load a new question you fool!", presenter.error);
        assertEquals(0, board.getTeam1().getScore());
        assertEquals(0, board.getTeam2().getScore());
    }

    @Test
    void gameOverAfterRoundEightTest() {
        // Round 8 was on a different question, so a guess on a new question means the game is over.
        dataAccessObject.setCurrentRoundRecord(new RoundRecord(8, "Some old question", new ArrayList<>()));

        RecordingPresenter presenter = new RecordingPresenter();
        QuestionInputInputBoundary interactor = new QuestionInputInteractor(dataAccessObject, presenter);

        interactor.execute(new QuestionInputInputData("Apple"));

        assertNull(presenter.output);
        assertEquals("The game is now over", presenter.error);
    }
}
