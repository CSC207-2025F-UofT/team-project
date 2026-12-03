package use_case.view_history;

import entity.Library;
import entity.QuizResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ViewHistoryInteractorTest {
    private List<QuizResult> saved;
    private RecordingPresenter presenter;
    private ViewHistoryInteractor interactor;

    /** Remembers what the interactor sent, so the tests can check it. */
    private static class RecordingPresenter implements ViewHistoryOutputBoundary {
        private ViewHistoryOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(ViewHistoryOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        saved = new ArrayList<>();
        presenter = new RecordingPresenter();
        // Fake DAO: returns the saved results with a matching name
        interactor = new ViewHistoryInteractor(presenter,
                name -> saved.stream().filter(r -> r.getUserName().equals(name)).toList());
    }

    @Test
    void testExecuteBlankNameFails() {
        interactor.execute(new ViewHistoryInputData("   "));

        assertEquals("Please enter a name.", presenter.error);
        assertNull(presenter.success);
    }

    @Test
    void testExecuteNoResultsFails() {
        interactor.execute(new ViewHistoryInputData("Yaohan"));

        assertEquals("No past results for Yaohan.", presenter.error);
        assertNull(presenter.success);
    }

    @Test
    void testExecuteResultsNewestFirst() {
        saved.add(new QuizResult("Yaohan", LocalDate.of(2026, 11, 18), List.of(0), Library.ROBARTS));
        saved.add(new QuizResult("Yaohan", LocalDate.of(2026, 11, 30), List.of(1), Library.EMMANUEL));
        saved.add(new QuizResult("Someone else", LocalDate.of(2026, 12, 1), List.of(2), Library.UC));

        interactor.execute(new ViewHistoryInputData(" Yaohan "));

        assertEquals(List.of("Nov 30, 2026 · Emmanuel College Library",
                "Nov 18, 2026 · Robarts Library"), presenter.success.getRows());
        assertNull(presenter.error);
    }
}
