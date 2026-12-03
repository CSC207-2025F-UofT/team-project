package use_case.save_result;

import entity.Library;
import entity.QuizResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SaveResultInteractorTest {
    private List<QuizResult> saved;
    private RecordingPresenter presenter;
    private SaveResultInteractor interactor;

    /** Remembers what the interactor sent, so the tests can check it. */
    private static class RecordingPresenter implements SaveResultOutputBoundary {
        private SaveResultOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(SaveResultOutputData outputData) {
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
        interactor = new SaveResultInteractor(presenter, saved::add);   // fake DAO: a list
    }

    @Test
    void testExecuteValidNameSavesResult() {
        interactor.execute(new SaveResultInputData(" Yaohan ", List.of(1, 0, 2), Library.GERSTEIN));

        assertEquals(1, saved.size());
        assertEquals("Yaohan", saved.get(0).getUserName());
        assertEquals(List.of(1, 0, 2), saved.get(0).getChosenIndices());
        assertEquals("Yaohan", presenter.success.getUserName());
        assertEquals(Library.GERSTEIN, presenter.success.getMatchedLibrary());
        assertNull(presenter.error);
    }

    @Test
    void testExecuteBlankNameFails() {
        interactor.execute(new SaveResultInputData("   ", List.of(1, 0, 2), Library.GERSTEIN));

        assertEquals("Please enter a name.", presenter.error);
        assertTrue(saved.isEmpty());
        assertNull(presenter.success);
    }
}
