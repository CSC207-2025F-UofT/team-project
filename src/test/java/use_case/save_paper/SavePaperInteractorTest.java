package use_case.save_paper;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SavePaperInteractorTest {
    private static final String PAPER = "https://example.org/paper";
    private InMemoryPaperLibraryDataAccess libraries;
    private PaperLibrary library;
    private RecordingPresenter presenter;
    private SavePaperInteractor interactor;

    @BeforeEach
    void setUp() {
        libraries = new InMemoryPaperLibraryDataAccess();
        library = new PaperLibrary();
        libraries.saveLibrary("alice", library);
        presenter = new RecordingPresenter();
        interactor = new SavePaperInteractor(libraries, presenter, "alice");
    }

    @Test
    void successTest() {
        PaperLibrary other = new PaperLibrary();
        other.savePaper(PAPER);
        libraries.saveLibrary("bob", other);

        interactor.execute(new SavePaperInputData(PAPER));

        assertEquals(1, presenter.successCalls);
        assertNull(presenter.errorMessage);
        assertEquals(List.of(PAPER), libraries.loadLibrary("alice").getSavedUrls());
        assertEquals(List.of(PAPER), libraries.loadLibrary("bob").getSavedUrls());
    }

    @Test
    void failureDuplicatePaperTest() {
        library.savePaper(PAPER);
        List<String> before = library.getSavedUrls();

        interactor.execute(new SavePaperInputData(PAPER));

        assertEquals(0, presenter.successCalls);
        assertEquals("Save failed: this paper is already in your library.", presenter.errorMessage);
        assertEquals(before, libraries.loadLibrary("alice").getSavedUrls());
    }

    @Test
    void failureInvalidLinkTest() {
        for (String url : new String[] {null, "", "   "}) {
            RecordingPresenter recorder = new RecordingPresenter();
            List<String> before = library.getSavedUrls();

            new SavePaperInteractor(libraries, recorder, "alice")
                    .execute(new SavePaperInputData(url));

            assertEquals(0, recorder.successCalls);
            assertEquals("This paper has no link to save", recorder.errorMessage);
            assertEquals(before, libraries.loadLibrary("alice").getSavedUrls());
        }
    }

    @Test
    void savesFirstPaperForNewUser() {
        new SavePaperInteractor(libraries, presenter, "new-user")
                .execute(new SavePaperInputData(PAPER));

        assertEquals(1, presenter.successCalls);
        assertNull(presenter.errorMessage);
        assertEquals(List.of(PAPER), libraries.loadLibrary("new-user").getSavedUrls());
        assertTrue(libraries.loadLibrary("alice").getSavedUrls().isEmpty());
    }

    private static final class RecordingPresenter implements SavePaperOutputBoundary {
        private int successCalls;
        private String errorMessage;

        @Override
        public void prepareSuccessView() {
            successCalls++;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
