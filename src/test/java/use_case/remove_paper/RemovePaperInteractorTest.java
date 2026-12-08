package use_case.remove_paper;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.PaperLibrary;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemovePaperInteractorTest {
    private static final String PAPER = "https://example.org/paper";
    private InMemoryPaperLibraryDataAccess libraries;
    private PaperLibrary library;
    private RecordingPresenter presenter;
    private RemovePaperInteractor interactor;

    @BeforeEach
    void setUp() {
        libraries = new InMemoryPaperLibraryDataAccess();
        library = new PaperLibrary();
        library.savePaper(PAPER);
        library.addGeneTag(PAPER, "g1");
        libraries.saveLibrary("alice", library);
        presenter = new RecordingPresenter();
        interactor = new RemovePaperInteractor(libraries, presenter, "alice");
    }

    @Test
    void successTest() {
        PaperLibrary other = new PaperLibrary();
        other.savePaper(PAPER);
        libraries.saveLibrary("bob", other);

        interactor.execute(new RemovePaperInputData(PAPER));

        assertEquals(1, presenter.successCalls);
        assertNull(presenter.errorMessage);
        assertFalse(libraries.loadLibrary("alice").containsPaper(PAPER));
        assertTrue(libraries.loadLibrary("alice").getGeneTags(PAPER).isEmpty());
        assertEquals(List.of(PAPER), libraries.loadLibrary("bob").getSavedUrls());
    }

    @Test
    void failureMissingPaperTest() {
        library.removePaper(PAPER);
        List<String> before = library.getSavedUrls();

        interactor.execute(new RemovePaperInputData(PAPER));

        assertEquals(0, presenter.successCalls);
        assertEquals("This paper is not in your library.", presenter.errorMessage);
        assertEquals(before, libraries.loadLibrary("alice").getSavedUrls());
    }

    @Test
    void failureInvalidLinkTest() {
        for (String url : new String[] {null, "", "   "}) {
            RecordingPresenter recorder = new RecordingPresenter();
            List<String> before = library.getSavedUrls();

            new RemovePaperInteractor(libraries, recorder, "alice")
                    .execute(new RemovePaperInputData(url));

            assertEquals(0, recorder.successCalls);
            assertEquals("This paper has no link to remove.", recorder.errorMessage);
            assertEquals(before, libraries.loadLibrary("alice").getSavedUrls());
        }
    }

    @Test
    void canRemoveChecksMembershipWithoutChangingLibraryOrPresenting() {
        assertTrue(interactor.canRemove(new RemovePaperInputData(PAPER)));
        for (String url : new String[] {null, "", "   ", "missing"}) {
            assertFalse(interactor.canRemove(new RemovePaperInputData(url)));
        }
        assertEquals(List.of(PAPER), library.getSavedUrls());
        assertEquals(0, presenter.successCalls);
        assertNull(presenter.errorMessage);
    }

    private static final class RecordingPresenter implements RemovePaperOutputBoundary {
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
