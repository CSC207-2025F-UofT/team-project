package use_case.organize_paper;

import data_access.GeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import entity.PaperLibrary;
import interface_adapter.organize_paper.OrganizePaperPresenter;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrganizePaperInteractorTest {
    private final InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
    private final GeneDataAccessObject genes = new GeneDataAccessObject();
    private final OrganizePaperViewModel viewModel = new OrganizePaperViewModel();
    private final OrganizePaperInteractor interactor = new OrganizePaperInteractor(
            libraries, genes, new OrganizePaperPresenter(viewModel), "alice");

    @BeforeEach
    void setUp() {
        genes.save(new Gene("g1", "BRCA1", Set.of()));
        genes.save(new Gene("g2", "TP53", Set.of()));
        final PaperLibrary library = new PaperLibrary();
        library.savePaper("paper-a");
        library.savePaper("paper-b");
        libraries.saveLibrary("alice", library);
    }

    @Test
    void addsMultipleTagsOnlyToSelectedPaperAndNotifiesView() {
        final int[] notifications = {0};
        viewModel.addListener(() -> notifications[0]++);
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1", "g2")));
        assertEquals(List.of("g1", "g2"), libraries.loadLibrary("alice").getGeneTags("paper-a"));
        assertTrue(libraries.loadLibrary("alice").getGeneTags("paper-b").isEmpty());
        assertEquals("Gene tags added to this paper.", viewModel.getState().getMessage());
        assertEquals(1, notifications[0]);
    }

    @Test
    void rejectsAnUnsavedPaperAndEmptySelection() {
        interactor.execute(new OrganizePaperInputData("missing", List.of("g1")));
        assertEquals("Select a paper saved in your library.", viewModel.getState().getMessage());
        interactor.execute(new OrganizePaperInputData("paper-a", List.of()));
        assertEquals("Select at least one gene tag.", viewModel.getState().getMessage());
        assertTrue(libraries.loadLibrary("alice").getGeneTags("paper-a").isEmpty());
    }

    @Test
    void validatesAllGenesBeforeChangingTheLibrary() {
        genes.delete("g2");
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1", "g2")));
        assertTrue(libraries.loadLibrary("alice").getGeneTags("paper-a").isEmpty());
        assertTrue(viewModel.getState().getMessage().contains("no longer exists"));
    }

    @Test
    void duplicatesDoNotMultiplyAndAddingAnotherTagKeepsExistingTags() {
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1", "g1")));
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1")));
        assertEquals("This paper already has all the selected gene tags.", viewModel.getState().getMessage());
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1", "g2")));
        assertEquals(List.of("g1", "g2"), libraries.loadLibrary("alice").getGeneTags("paper-a"));
    }

    @Test
    void personalTagsDoNotAffectAnotherUsersSamePaper() {
        final PaperLibrary bobLibrary = new PaperLibrary();
        bobLibrary.savePaper("paper-a");
        libraries.saveLibrary("bob", bobLibrary);
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1")));
        assertTrue(bobLibrary.getGeneTags("paper-a").isEmpty());
    }

    @Test
    void deletingAndResavingPaperDoesNotRestoreOldTags() {
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1")));
        final PaperLibrary library = libraries.loadLibrary("alice");
        library.removePaper("paper-a");
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g2")));
        assertEquals("Select a paper saved in your library.", viewModel.getState().getMessage());
        library.savePaper("paper-a");
        assertTrue(library.getGeneTags("paper-a").isEmpty());
    }

    @Test
    void refreshingUsesCurrentGeneNamesWithoutLosingAssociations() {
        interactor.execute(new OrganizePaperInputData("paper-a", List.of("g1")));
        genes.getGeneById("g1").setName("Updated name");
        interactor.load();
        assertEquals("Updated name", viewModel.getState().getGeneNames().get("g1"));
        assertEquals(List.of("g1"), viewModel.getState().getPaperTags().get("paper-a"));
    }

    @Test
    void loadsAnEmptyLibraryAndEmptyGeneCollection() {
        final OrganizePaperViewModel emptyModel = new OrganizePaperViewModel();
        new OrganizePaperInteractor(libraries, new GeneDataAccessObject(),
                new OrganizePaperPresenter(emptyModel), "new-user").load();
        assertTrue(emptyModel.getState().getPaperTags().isEmpty());
        assertTrue(emptyModel.getState().getGeneNames().isEmpty());
    }

    @Test
    void recordsSuccessOutputAndStoredTagsWithoutRealPresenter() {
        RecordingPresenter recorder = new RecordingPresenter();
        new OrganizePaperInteractor(libraries, genes, recorder, "alice")
                .execute(new OrganizePaperInputData("paper-a", List.of("g1", "g2")));

        assertNotNull(recorder.outputData);
        assertNull(recorder.errorMessage);
        assertNull(recorder.libraryData);
        assertEquals(List.of("g1", "g2"), recorder.outputData.getPaperTags().get("paper-a"));
        assertEquals("BRCA1", recorder.outputData.getGeneNames().get("g1"));
        assertEquals(List.of("g1", "g2"), libraries.loadLibrary("alice").getGeneTags("paper-a"));
        assertTrue(libraries.loadLibrary("alice").getGeneTags("paper-b").isEmpty());
    }

    @Test
    void recordsValidationFailuresWithoutSuccessOrPartialUpdates() {
        OrganizePaperInputData[] inputs = {
                new OrganizePaperInputData(null, List.of("g1")),
                new OrganizePaperInputData("missing", List.of("g1")),
                new OrganizePaperInputData("paper-a", null),
                new OrganizePaperInputData("paper-a", List.of("g1", "missing")),
                new OrganizePaperInputData("paper-a", java.util.Arrays.asList("g1", null))
        };
        String[] errors = {
                "Select a paper saved in your library.",
                "Select a paper saved in your library.",
                "Select at least one gene tag.",
                "A selected gene no longer exists. Refresh and select again.",
                "A selected gene no longer exists. Refresh and select again."
        };
        for (int index = 0; index < inputs.length; index++) {
            RecordingPresenter recorder = new RecordingPresenter();
            new OrganizePaperInteractor(libraries, genes, recorder, "alice").execute(inputs[index]);

            assertNull(recorder.outputData);
            assertNull(recorder.libraryData);
            assertEquals(errors[index], recorder.errorMessage);
            assertTrue(libraries.loadLibrary("alice").getGeneTags("paper-a").isEmpty());
        }
    }

    @Test
    void recordsDuplicateTagFailureWithoutChangingTags() {
        libraries.loadLibrary("alice").addGeneTag("paper-a", "g1");
        RecordingPresenter recorder = new RecordingPresenter();
        new OrganizePaperInteractor(libraries, genes, recorder, "alice")
                .execute(new OrganizePaperInputData("paper-a", List.of("g1")));

        assertNull(recorder.outputData);
        assertEquals("This paper already has all the selected gene tags.", recorder.errorMessage);
        assertEquals(List.of("g1"), libraries.loadLibrary("alice").getGeneTags("paper-a"));
    }

    @Test
    void loadRecordsLibraryOutputWithoutReportingAnEdit() {
        RecordingPresenter recorder = new RecordingPresenter();
        new OrganizePaperInteractor(libraries, genes, recorder, "alice").load();

        assertNotNull(recorder.libraryData);
        assertEquals(Set.of("paper-a", "paper-b"), recorder.libraryData.getPaperTags().keySet());
        assertEquals("TP53", recorder.libraryData.getGeneNames().get("g2"));
        assertNull(recorder.outputData);
        assertNull(recorder.errorMessage);
    }

    private static final class RecordingPresenter implements OrganizePaperOutputBoundary {
        private OrganizePaperOutputData outputData;
        private OrganizePaperOutputData libraryData;
        private String errorMessage;

        @Override
        public void prepareLibraryView(OrganizePaperOutputData data) {
            libraryData = data;
        }

        @Override
        public void prepareSuccessView(OrganizePaperOutputData data) {
            outputData = data;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }
}
