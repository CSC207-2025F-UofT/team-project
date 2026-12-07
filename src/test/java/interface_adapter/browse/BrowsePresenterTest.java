package interface_adapter.browse;

import entity.Attempt;
import entity.Question;
import entity.Quiz;

import interface_adapter.ViewManagerModel;
import use_case.browse.BrowseOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BrowsePresenterTest {

    private BrowseViewModel viewModel;
    private ViewManagerModel manager;
    private BrowsePresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new BrowseViewModel();
        manager = new ViewManagerModel();
        presenter = new BrowsePresenter(viewModel, manager);
    }

    @Test
    void presenterFormatsQuizAndAttempt() {

        Question question = new Question(
                "Capital of Canada?",
                List.of("Toronto", "Ottawa"),
                1,
                "Geography",
                "easy"
        );

        Quiz quiz = new Quiz(
                "quiz-001",
                "Geography",
                List.of(question),
                1000L
        );

        Attempt attempt = new Attempt(
                "attempt-001",
                quiz.getId(),
                quiz.getName(),
                quiz.getQuestions(),
                List.of(1),
                1,
                2000L
        );

        presenter.prepareList(new BrowseOutputData(
                List.of(quiz),
                List.of(attempt)
        ));

        BrowseState state = viewModel.getState();

        assertEquals(1, state.getQuizzes().size());
        assertEquals(1, state.getAttempts().size());

        assertEquals("quiz-001",
                state.getQuizzes().get(0).id);

        assertEquals("Geography",
                state.getQuizzes().get(0).name);

        assertEquals("1",
                state.getQuizzes().get(0).detail);

        assertEquals("attempt-001",
                state.getAttempts().get(0).id);

        assertEquals("1/1",
                state.getAttempts().get(0).detail);

        assertEquals("", state.getErrorMessage());

        assertEquals("browse", manager.getState());
    }

    @Test
    void presenterDisplaysError() {

        presenter.prepareFailView("Load failed");

        BrowseState state = viewModel.getState();

        assertEquals("Load failed",
                state.getErrorMessage());

        assertTrue(state.getQuizzes().isEmpty());
        assertTrue(state.getAttempts().isEmpty());

        assertEquals("browse", manager.getState());
    }

    @Test
    void presenterHandlesEmptyLists() {

        presenter.prepareList(new BrowseOutputData(
                List.of(),
                List.of()
        ));

        BrowseState state = viewModel.getState();

        assertTrue(state.getQuizzes().isEmpty());
        assertTrue(state.getAttempts().isEmpty());

        assertEquals("", state.getErrorMessage());
    }

    @Test
    void successfulRefreshClearsPreviousError() {

        presenter.prepareFailView("Load failed");

        presenter.prepareList(new BrowseOutputData(
                List.of(),
                List.of()
        ));

        assertEquals("",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void clearFailurePreservesDisplayedData() {

        BrowseState.Row quizRow = new BrowseState.Row(
                "quiz-001", "Geography", "1", "2026-12-06");

        BrowseState.Row attemptRow = new BrowseState.Row(
                "attempt-001", "Geography", "1/1", "2026-12-06");

        viewModel.setState(new BrowseState(
                List.of(quizRow),
                List.of(attemptRow),
                ""
        ));

        presenter.prepareClearFailView(
                "Unable to clear saved quizzes.");

        BrowseState state = viewModel.getState();

        assertEquals(List.of(quizRow), state.getQuizzes());
        assertEquals(List.of(attemptRow), state.getAttempts());

        assertEquals(
                "Unable to clear saved quizzes.",
                state.getErrorMessage()
        );

        assertEquals("browse", manager.getState());
    }
}
