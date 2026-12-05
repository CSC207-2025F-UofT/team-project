package use_case.save_result;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.QuizResultData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SaveResultInteractorTest {
    private List<QuizResultData> saved;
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
        interactor.execute(new SaveResultInputData(" Yaohan ", List.of(1, 0, 2), "GERSTEIN"));

        assertEquals(1, saved.size());
        assertEquals("Yaohan", saved.get(0).userName());
        assertEquals(List.of(1, 0, 2), saved.get(0).chosenIndices());
        assertEquals("Yaohan", presenter.success.savedResult().userName());
        assertEquals("GERSTEIN", saved.get(0).libraryId());
        assertEquals("Gerstein Library", presenter.success.libraryName());
        assertEquals(saved.get(0), presenter.success.savedResult());
        assertNull(presenter.error);
    }

    @Test
    void testExecuteBlankNameFails() {
        interactor.execute(new SaveResultInputData("   ", List.of(1, 0, 2), "GERSTEIN"));

        assertEquals("Please enter a name.", presenter.error);
        assertTrue(saved.isEmpty());
        assertNull(presenter.success);
    }
}
