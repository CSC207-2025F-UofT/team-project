package use_case.view_papers_by_gene;

import data_access.GeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import entity.PaperLibrary;
import interface_adapter.view_papers_by_gene.ViewPapersByGenePresenter;
import interface_adapter.view_papers_by_gene.ViewPapersByGeneViewModel;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewPapersByGeneInteractorTest {
    @Test
    void searchesTagsByNameAndOnlyReturnsCurrentUsersSavedPapers() {
        GeneDataAccessObject genes = new GeneDataAccessObject();
        Gene gene = new Gene("BRCA1", Set.of());
        genes.save(gene);
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary mine = new PaperLibrary();
        mine.savePaper("https://example.com/tagged");
        mine.savePaper("https://example.com/untagged");
        mine.addGeneTag("https://example.com/tagged", gene.getId());
        libraries.saveLibrary("me", mine);
        PaperLibrary other = new PaperLibrary();
        other.savePaper("https://example.com/private");
        other.addGeneTag("https://example.com/private", gene.getId());
        libraries.saveLibrary("other", other);
        ViewPapersByGeneViewModel model = new ViewPapersByGeneViewModel();
        ViewPapersByGeneInteractor interactor = new ViewPapersByGeneInteractor(
                libraries, genes, new ViewPapersByGenePresenter(model), "me");
        interactor.execute(new ViewPapersByGeneInputData(" brca1 "));
        assertEquals(List.of("https://example.com/tagged"), model.getState().getSavedUrls());
        interactor.execute(new ViewPapersByGeneInputData("BRCA"));
        assertTrue(model.getState().getSavedUrls().isEmpty());
        assertEquals("No saved papers found for this gene.", model.getState().getMessage());
        interactor.execute(new ViewPapersByGeneInputData("BRCA1"));
        mine.removePaper("https://example.com/tagged");
        interactor.execute(new ViewPapersByGeneInputData("BRCA1"));
        assertTrue(model.getState().getSavedUrls().isEmpty());
        interactor.execute(new ViewPapersByGeneInputData("  "));
        assertEquals("Enter a gene name.", model.getState().getMessage());
    }

    @Test
    void matchesRenamedGenesThroughStableTagIds() {
        GeneDataAccessObject genes = new GeneDataAccessObject();
        Gene gene = new Gene("old", Set.of());
        genes.save(gene);
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("paper");
        library.addGeneTag("paper", gene.getId());
        libraries.saveLibrary("me", library);
        gene.setName("new");
        ViewPapersByGeneViewModel model = new ViewPapersByGeneViewModel();
        new ViewPapersByGeneInteractor(libraries, genes, new ViewPapersByGenePresenter(model), "me")
                .execute(new ViewPapersByGeneInputData("new"));
        assertEquals(List.of("paper"), model.getState().getSavedUrls());
    }

    @Test
    void orthologNamesResolveToTheSameTagsWithoutDuplicatesOrOtherUsersPapers() {
        GeneDataAccessObject genes = new GeneDataAccessObject();
        Gene first = new Gene("BRCA1", Set.of("Brca1-mouse", "shared"));
        Gene second = new Gene("another", Set.of("shared"));
        genes.save(first);
        genes.save(second);
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("both-tags");
        library.savePaper("second-tag");
        library.savePaper("untagged");
        library.addGeneTag("both-tags", first.getId());
        library.addGeneTag("both-tags", second.getId());
        library.addGeneTag("second-tag", second.getId());
        libraries.saveLibrary("me", library);
        PaperLibrary other = new PaperLibrary();
        other.savePaper("private");
        other.addGeneTag("private", first.getId());
        libraries.saveLibrary("other", other);
        ViewPapersByGeneViewModel model = new ViewPapersByGeneViewModel();
        ViewPapersByGeneInteractor interactor = new ViewPapersByGeneInteractor(
                libraries, genes, new ViewPapersByGenePresenter(model), "me");
        interactor.execute(new ViewPapersByGeneInputData(" BRCA1-MOUSE "));
        assertEquals(List.of("both-tags"), model.getState().getSavedUrls());
        interactor.execute(new ViewPapersByGeneInputData("shared"));
        assertEquals(List.of("both-tags", "second-tag"), model.getState().getSavedUrls());
        interactor.execute(new ViewPapersByGeneInputData("mouse"));
        assertTrue(model.getState().getSavedUrls().isEmpty());
        assertEquals("No saved papers found for this gene.", model.getState().getMessage());
    }

    @Test
    void recordsMatchingPapersWithoutRealPresenter() {
        GeneDataAccessObject genes = new GeneDataAccessObject();
        genes.save(new Gene("g1", "BRCA1", Set.of("Brca1-mouse")));
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        PaperLibrary library = new PaperLibrary();
        library.savePaper("tagged");
        library.savePaper("untagged");
        library.addGeneTag("tagged", "g1");
        libraries.saveLibrary("alice", library);
        PaperLibrary other = new PaperLibrary();
        other.savePaper("private");
        other.addGeneTag("private", "g1");
        libraries.saveLibrary("bob", other);

        for (String query : List.of(" brca1 ", " BRCA1-MOUSE ")) {
            RecordingPresenter recorder = new RecordingPresenter();
            new ViewPapersByGeneInteractor(libraries, genes, recorder, "alice")
                    .execute(new ViewPapersByGeneInputData(query));

            assertNotNull(recorder.outputData);
            assertNull(recorder.errorMessage);
            assertEquals(List.of("tagged"), recorder.outputData.getSavedUrls());
            assertEquals(List.of("tagged", "untagged"), library.getSavedUrls());
            assertEquals(List.of("private"), other.getSavedUrls());
        }
    }

    @Test
    void noMatchesRecordsEmptySuccessTest() {
        RecordingPresenter recorder = new RecordingPresenter();
        new ViewPapersByGeneInteractor(new InMemoryPaperLibraryDataAccess(),
                new GeneDataAccessObject(), recorder, "alice")
                .execute(new ViewPapersByGeneInputData("unknown"));

        assertNotNull(recorder.outputData);
        assertTrue(recorder.outputData.getSavedUrls().isEmpty());
        assertNull(recorder.errorMessage);
    }

    @Test
    void blankGeneRecordsFailureWithoutSuccessTest() {
        RecordingPresenter recorder = new RecordingPresenter();
        new ViewPapersByGeneInteractor(new InMemoryPaperLibraryDataAccess(),
                new GeneDataAccessObject(), recorder, "alice")
                .execute(new ViewPapersByGeneInputData("   "));

        assertNull(recorder.outputData);
        assertEquals("Enter a gene name.", recorder.errorMessage);
    }

    private static final class RecordingPresenter implements ViewPapersByGeneOutputBoundary {
        private ViewPapersByGeneOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(ViewPapersByGeneOutputData output) {
            outputData = output;
        }

        @Override
        public void prepareFailView(String message) {
            errorMessage = message;
        }
    }
}
