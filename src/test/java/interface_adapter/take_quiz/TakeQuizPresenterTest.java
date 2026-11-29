package interface_adapter.take_quiz;

import org.junit.jupiter.api.Test;
import use_case.take_quiz.TakeQuizQuestionOutputData;
import use_case.take_quiz.TakeQuizResultOutputData;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TakeQuizPresenterTest {

    /** Progress text, options and answers are passed to the view model. */
    @Test
    void testPrepareQuestionViewShowsProgressAndOptions() {
        TakeQuizViewModel viewModel = new TakeQuizViewModel();
        new TakeQuizPresenter(viewModel).prepareQuestionView(
                new TakeQuizQuestionOutputData(3, 9, "Q3", List.of("A", "B"), List.of(1, 0)));

        assertEquals("Question 3 of 9", viewModel.getProgressText());
        assertEquals(2, viewModel.getAnsweredCount());
        assertEquals(List.of("A", "B"), viewModel.getOptionTexts());
        assertEquals(List.of(1, 0), viewModel.getChosenIndices());
        assertFalse(viewModel.isLastQuestion());
        assertFalse(viewModel.isShowingResult());
    }

    /** The last question is marked, so the button can say "See my result". */
    @Test
    void testPrepareQuestionViewMarksLastQuestion() {
        TakeQuizViewModel viewModel = new TakeQuizViewModel();
        new TakeQuizPresenter(viewModel).prepareQuestionView(
                new TakeQuizQuestionOutputData(9, 9, "Q9", List.of("A"), List.of(0, 0, 0, 0, 0, 0, 0, 0)));

        assertTrue(viewModel.isLastQuestion());
    }

    /** The result screen shows the matched library, and an earlier error is cleared. */
    @Test
    void testPrepareResultViewShowsLibraryAndClearsError() {
        TakeQuizViewModel viewModel = new TakeQuizViewModel();
        TakeQuizPresenter presenter = new TakeQuizPresenter(viewModel);
        presenter.prepareFailView("old error");

        Map<String, Integer> scores = new LinkedHashMap<>();
        scores.put("Gerstein Library", 3);
        scores.put("Robarts Library", 1);
        presenter.prepareResultView(new TakeQuizResultOutputData("GERSTEIN", "Gerstein Library",
                List.of("Description A", "Description B"), scores, List.of(1, 1)));

        assertTrue(viewModel.isShowingResult());
        assertNull(viewModel.getError());
        assertEquals("GERSTEIN", viewModel.getMatchedLibraryId());
        assertEquals("Gerstein Library", viewModel.getMatchedLibraryName());
        assertTrue(List.of("Description A", "Description B").contains(viewModel.getMatchedLibraryDescription()));
        assertEquals(List.of(1, 1), viewModel.getChosenIndices());
    }

    /** An error keeps the current question on screen and only adds the warning. */
    @Test
    void testPrepareFailViewKeepsCurrentQuestion() {
        TakeQuizViewModel viewModel = new TakeQuizViewModel();
        TakeQuizPresenter presenter = new TakeQuizPresenter(viewModel);
        presenter.prepareQuestionView(new TakeQuizQuestionOutputData(1, 9, "Q1", List.of("A"), List.of()));
        presenter.prepareFailView("Please choose one of the options for question 1.");

        assertEquals("Please choose one of the options for question 1.", viewModel.getError());
        assertEquals("Q1", viewModel.getQuestionText());
    }
}