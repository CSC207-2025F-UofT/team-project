
package use_case.browse;

import entity.Attempt;
import entity.Question;
import entity.Quiz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BrowseInteractorTest {

    private BrowseDataAccessInterface dataAccess;
    private BrowseOutputBoundary presenter;
    private BrowseInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = mock(BrowseDataAccessInterface.class);
        presenter = mock(BrowseOutputBoundary.class);

        interactor = new BrowseInteractor(dataAccess, presenter);
    }

    @Test
    void refreshLoadsQuizzesAndAttempts() {

        Question question = new Question(
                "Capital of Canada?",
                List.of("Toronto", "Ottawa"),
                1,
                "Geography",
                "easy"
        );

        Quiz quiz = new Quiz(
                "quiz-001",
                "Geography Quiz",
                List.of(question),
                0L
        );

        Attempt attempt = new Attempt(
                "attempt-001",
                "quiz-001",
                "Geography Quiz",
                List.of(question),
                List.of(1),
                1,
                0L
        );

        when(dataAccess.loadAllQuizzes())
                .thenReturn(List.of(quiz));

        when(dataAccess.loadAllAttempts())
                .thenReturn(List.of(attempt));

        interactor.refresh();

        ArgumentCaptor<BrowseOutputData> captor =
                ArgumentCaptor.forClass(BrowseOutputData.class);

        verify(presenter).prepareList(captor.capture());

        BrowseOutputData result = captor.getValue();

        assertEquals(List.of(quiz), result.getQuizzes());
        assertEquals(List.of(attempt), result.getAttempts());

        verify(presenter, never()).prepareFailView(anyString());
    }

    @Test
    void refreshWithNoSavedData() {

        when(dataAccess.loadAllQuizzes())
                .thenReturn(List.of());

        when(dataAccess.loadAllAttempts())
                .thenReturn(List.of());

        interactor.refresh();

        ArgumentCaptor<BrowseOutputData> captor =
                ArgumentCaptor.forClass(BrowseOutputData.class);

        verify(presenter).prepareList(captor.capture());

        BrowseOutputData result = captor.getValue();

        assertTrue(result.getQuizzes().isEmpty());
        assertTrue(result.getAttempts().isEmpty());

        verify(presenter, never()).prepareFailView(anyString());
    }

    @Test
    void refreshFailsWhenQuizzesCannotLoad() {

        when(dataAccess.loadAllQuizzes())
                .thenThrow(new RuntimeException("Load failed"));

        interactor.refresh();

        verify(presenter).prepareFailView(
                "Unable to load quizzes or attempts."
        );

        verify(presenter, never()).prepareList(any());
    }

    @Test
    void refreshFailsWhenAttemptsCannotLoad() {

        when(dataAccess.loadAllQuizzes())
                .thenReturn(List.of());

        when(dataAccess.loadAllAttempts())
                .thenThrow(new RuntimeException("Load failed"));

        interactor.refresh();

        verify(presenter).prepareFailView(
                "Unable to load quizzes or attempts."
        );

        verify(presenter, never()).prepareList(any());
    }

    @Test
    void clearQuizzesRefreshesLists() {

        when(dataAccess.loadAllQuizzes())
                .thenReturn(List.of());

        when(dataAccess.loadAllAttempts())
                .thenReturn(List.of());

        interactor.clearQuizzes();

        verify(dataAccess).clearAllQuizzes();
        verify(dataAccess, never()).clearAllAttempts();

        verify(dataAccess).loadAllQuizzes();
        verify(dataAccess).loadAllAttempts();

        verify(presenter).prepareList(any(BrowseOutputData.class));
        verify(presenter, never()).prepareClearFailView(anyString());
    }

    @Test
    void clearHistoryRefreshesLists() {

        when(dataAccess.loadAllQuizzes())
                .thenReturn(List.of());

        when(dataAccess.loadAllAttempts())
                .thenReturn(List.of());

        interactor.clearHistory();

        verify(dataAccess).clearAllAttempts();
        verify(dataAccess, never()).clearAllQuizzes();

        verify(dataAccess).loadAllQuizzes();
        verify(dataAccess).loadAllAttempts();

        verify(presenter).prepareList(any(BrowseOutputData.class));
        verify(presenter, never()).prepareClearFailView(anyString());
    }

    @Test
    void clearQuizzesHandlesStorageFailure() {

        doThrow(new RuntimeException("Storage unavailable"))
                .when(dataAccess).clearAllQuizzes();

        interactor.clearQuizzes();

        verify(presenter).prepareClearFailView(
                "Unable to clear saved quizzes.");

        verify(presenter, never()).prepareList(any());
        verify(dataAccess, never()).loadAllQuizzes();
        verify(dataAccess, never()).clearAllAttempts();
    }

    @Test
    void clearHistoryHandlesStorageFailure() {

        doThrow(new RuntimeException("Storage unavailable"))
                .when(dataAccess).clearAllAttempts();

        interactor.clearHistory();

        verify(presenter).prepareClearFailView(
                "Unable to clear attempt history.");

        verify(presenter, never()).prepareList(any());
        verify(dataAccess, never()).loadAllAttempts();
        verify(dataAccess, never()).clearAllQuizzes();
    }
}
