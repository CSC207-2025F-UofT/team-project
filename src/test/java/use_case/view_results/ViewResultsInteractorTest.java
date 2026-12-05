package use_case.view_results;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.Attempt;
import entity.Question;

class ViewResultsInteractorTest {
    private RecordingPresenter presenter;
    private ViewResultsInteractor interactor;

    @BeforeEach
    void setUp() {
        final List<Question> questions = List.of(
                new Question("Capital of France?", List.of("Berlin", "Paris"), 1, "Geography", "easy"),
                new Question("The Red Planet?", List.of("Venus", "Mars"), 1, "Science", "easy"),
                new Question("Sides on a hexagon?", List.of("6", "7"), 0, "Mathematics", "easy"));
        // Answers: right, wrong, skipped.
        final Attempt attempt = new Attempt("a1", "q1", "Warmup", questions, List.of(1, 0, -1), 1, 0L);

        final ViewResultsDataAccessInterface dataAccessObject = id -> id.equals("a1") ? Optional.of(attempt)
                : Optional.empty();
        presenter = new RecordingPresenter();
        interactor = new ViewResultsInteractor(dataAccessObject, presenter);
    }

    @Test
    void showsSummaryOfAttempt() {
        interactor.execute(new ViewResultsInputData("a1"));

        assertEquals("Warmup", presenter.results.getQuizName());
        assertEquals(1, presenter.results.getScore());
        assertEquals(3, presenter.results.getTotalQuestions());
        assertEquals(3, presenter.results.getRows().size());
        assertNull(presenter.error);
    }

    @Test
    void marksCorrectAnswer() {
        interactor.execute(new ViewResultsInputData("a1"));

        final ViewResultsOutputData.Row row = presenter.results.getRows().get(0);
        assertEquals("Capital of France?", row.getQuestionText());
        assertEquals("Paris", row.getYourAnswer());
        assertEquals("Paris", row.getCorrectAnswer());
        assertTrue(row.isCorrect());
    }

    @Test
    void marksWrongAnswer() {
        interactor.execute(new ViewResultsInputData("a1"));

        final ViewResultsOutputData.Row row = presenter.results.getRows().get(1);
        assertEquals("Venus", row.getYourAnswer());
        assertEquals("Mars", row.getCorrectAnswer());
        assertFalse(row.isCorrect());
    }

    @Test
    void marksSkippedAnswer() {
        interactor.execute(new ViewResultsInputData("a1"));

        final ViewResultsOutputData.Row row = presenter.results.getRows().get(2);
        assertEquals("(skipped)", row.getYourAnswer());
        assertEquals("6", row.getCorrectAnswer());
        assertFalse(row.isCorrect());
    }

    @Test
    void failsWhenAttemptDoesNotExist() {
        interactor.execute(new ViewResultsInputData("missing"));

        assertEquals("Attempt not found: missing", presenter.error);
        assertNull(presenter.results);
    }

    @Test
    void failsWhenStorageCannotBeRead() {
    final ViewResultsDataAccessInterface brokenStorage = id -> {
      throw new IllegalStateException("attempts.json is corrupt");
    };

    new ViewResultsInteractor(brokenStorage, presenter).execute(new ViewResultsInputData("a1"));

    assertEquals("Unable to load attempt results.", presenter.error);
    assertNull(presenter.results);
  }

    /** A presenter that remembers what it was asked to show. */
    private static class RecordingPresenter implements ViewResultsOutputBoundary {
        private ViewResultsOutputData results;
        private String error;

        @Override
        public void prepareSuccessView(ViewResultsOutputData outputData) {
            results = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}