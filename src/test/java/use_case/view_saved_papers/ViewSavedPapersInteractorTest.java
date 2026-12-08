package use_case.view_saved_papers;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewSavedPapersInteractorTest {
    @Test
    void successTest() {
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("paper-a");
        library.savePaper("paper-b");
        libraries.saveLibrary("alice", library);
        PaperLibrary other = new PaperLibrary();
        other.savePaper("private-paper");
        libraries.saveLibrary("bob", other);
        RecordingPresenter presenter = new RecordingPresenter();

        new ViewSavedPapersInteractor(libraries, presenter, "alice").execute();

        assertNotNull(presenter.outputData);
        assertEquals(1, presenter.successCalls);
        assertEquals(List.of("paper-a", "paper-b"), presenter.outputData.getSavedUrls());
        assertEquals(List.of("paper-a", "paper-b"), library.getSavedUrls());
        assertEquals(List.of("private-paper"), other.getSavedUrls());
    }

    @Test
    void emptyLibraryTest() {
        RecordingPresenter presenter = new RecordingPresenter();
        new ViewSavedPapersInteractor(new InMemoryPaperLibraryDataAccess(), presenter, "new-user")
                .execute();

        assertNotNull(presenter.outputData);
        assertEquals(1, presenter.successCalls);
        assertTrue(presenter.outputData.getSavedUrls().isEmpty());
    }

    @Test
    void refreshReadsCurrentLibraryTest() {
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("paper");
        libraries.saveLibrary("alice", library);
        RecordingPresenter presenter = new RecordingPresenter();
        ViewSavedPapersInteractor interactor = new ViewSavedPapersInteractor(libraries, presenter, "alice");
        interactor.execute();
        assertNotNull(presenter.outputData);
        ViewSavedPapersOutputData original = presenter.outputData;
        library.removePaper("paper");

        interactor.execute();

        assertEquals(2, presenter.successCalls);
        assertTrue(presenter.outputData.getSavedUrls().isEmpty());
        assertEquals(List.of("paper"), original.getSavedUrls());
    }

    private static final class RecordingPresenter implements ViewSavedPapersOutputBoundary {
        private ViewSavedPapersOutputData outputData;
        private int successCalls;

        @Override
        public void prepareSuccessView(ViewSavedPapersOutputData outputData) {
            this.outputData = outputData;
            successCalls++;
        }
    }
}
