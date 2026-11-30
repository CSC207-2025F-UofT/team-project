package use_case.take_quiz;

import entity.AnswerOption;
import entity.Library;
import entity.Question;
import entity.Quiz;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TakeQuizInteractorTest {
    private RecordingPresenter presenter;
    private TakeQuizInteractor interactor;

    /**
     * a 2 question quiz
     */

    private static Quiz smallQuiz() {
        return new Quiz("Test quiz", List.of(
                new Question("Q1", List.of(
                        new AnswerOption("Robarts option", Map.of(Library.ROBARTS, 2)),
                        new AnswerOption("Gerstein option", Map.of(Library.GERSTEIN, 2)))),
                new Question("Q2", List.of(
                        new AnswerOption("A", Map.of(Library.ROBARTS, 1)),
                        new AnswerOption("B", Map.of(Library.GERSTEIN, 1)),
                        new AnswerOption("C", Map.of(Library.GRAHAM, 3))))));
    }

    private static class RecordingPresenter implements TakeQuizOutputBoundary {
        private TakeQuizQuestionOutputData question;
        private TakeQuizResultOutputData result;
        private String error;

        @Override
        public void prepareQuestionView(TakeQuizQuestionOutputData outputData) {
            question = outputData;
        }

        @Override
        public void prepareResultView(TakeQuizResultOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        presenter = new RecordingPresenter();
        interactor = new TakeQuizInteractor(TakeQuizInteractorTest::smallQuiz, presenter);
    }

    private void execute(List<Integer> answers) {
        interactor.execute(new TakeQuizInputData(answers));
    }

    /**
     * No answers yet, the first question is shown with its options.
     */
    @Test
    void testExecuteNoAnswersShowsFirstQuestion() {
        execute(List.of());

        assertNotNull(presenter.question);
        assertEquals(1, presenter.question.getQuestionNumber());
        assertEquals(2, presenter.question.getTotalQuestions());
        assertEquals("Q1", presenter.question.getQuestionText());
        assertEquals(List.of("Robarts option", "Gerstein option"), presenter.question.getOptionTexts());
    }

    /**
     * One answer, the second question is shown and the answer is handed back.
     */
    @Test
    void testExecuteOneAnswerShowsSecondQuestion() {
        execute(List.of(0));

        assertEquals(2, presenter.question.getQuestionNumber());
        assertEquals("Q2", presenter.question.getQuestionText());
        assertEquals(List.of(0), presenter.question.getChosenSoFar());
        assertNull(presenter.result);
    }

    /**
     * All answers, the library with the highest score is matched.
     */
    @Test
    void testExecuteAllAnswersShowsMatchedLibrary() {
        execute(List.of(1, 1));

        assertNotNull(presenter.result);
        assertEquals("GERSTEIN", presenter.result.getMatchedLibraryId());
        assertEquals("Gerstein Library", presenter.result.getMatchedLibraryName());
        assertEquals(3, (int) presenter.result.getScoresByLibraryName().get("Gerstein Library"));
        assertEquals(List.of(1, 1), presenter.result.getChosenIndices());
        assertNull(presenter.question);
    }

    /**
     * Scores are listed highest first.
     */
    @Test
    void testExecuteScoresListedHighestFirst() {
        execute(List.of(0, 2));

        List<String> order = List.copyOf(presenter.result.getScoresByLibraryName().keySet());
        assertEquals("Graham Library", order.get(0));
        assertEquals("Robarts Library", order.get(1));
    }

    // ---- invalid input: error ----
    @Test
    void testExecuteNoOptionChosenFails() {
        execute(List.of(-1));

        assertEquals("Please choose one of the options for question 1.", presenter.error);
        assertNull(presenter.question);
    }

    @Test
    void testExecuteOptionJustOutOfRangeFails() {
        execute(List.of(0, 3));

        assertEquals("Please choose one of the options for question 2.", presenter.error);
        assertNull(presenter.result);
    }

    @Test
    void testExecuteTooManyAnswersFails() {
        execute(List.of(0, 0, 0));

        assertEquals("There are more answers than questions.", presenter.error);
    }

    @Test
    void testExecuteTieRankedListStartsWithMatch() {
        Quiz tiedQuiz = new Quiz("Tied quiz", List.of(
                new Question("Q1", List.of(
                        new AnswerOption("Both", Map.of(Library.ROBARTS, 1, Library.GERSTEIN, 1)),
                        new AnswerOption("Graham", Map.of(Library.GRAHAM, 1))))));
        TakeQuizInteractor tiedInteractor = new TakeQuizInteractor(() -> tiedQuiz, presenter);

        // the tie is broken at random, so repeat to cover both outcomes
        for (int i = 0; i < 50; i++) {
            tiedInteractor.execute(new TakeQuizInputData(List.of(0)));
            String first = presenter.result.getScoresByLibraryName().keySet().iterator().next();
            assertEquals(presenter.result.getMatchedLibraryName(), first);
        }
    }
}