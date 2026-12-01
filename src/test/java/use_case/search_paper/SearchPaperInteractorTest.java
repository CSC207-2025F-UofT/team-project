package use_case.search_paper;

import entity.SearchedPaper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPaperInteractorTest {

    @Test
    void deduplicatesMergesReranksAndTruncatesAcrossMultipleSources() {
        SearchPaperDataAccessInterface arxivStub = (query, maxCount) -> {
            ArrayList<SearchedPaper> list = new ArrayList<>();
            // Weak relevance paper ranked #1 in arXiv
            list.add(new SearchedPaper(
                    "",
                    "General Survey of Computational Methods",
                    "Author A",
                    "Broad overview mentioning bioinformatics.",
                    new ArrayList<>(),
                    "http://arxiv.org/abs/2401.00001"));
            // Preprint without DOI yet, matches title of published paper in PubMed
            list.add(new SearchedPaper(
                    "",
                    "BRCA1 and TP53 Signaling in Breast Cancer!",
                    "Alice Smith, Bob Jones",
                    "Short preprint abstract on BRCA1.",
                    new ArrayList<>(List.of("BRCA1")),
                    "http://arxiv.org/abs/2311.99999"));
            // Duplicate by DOI (with https://doi.org/ prefix)
            list.add(new SearchedPaper(
                    "https://doi.org/10.1038/s41586-024-00001",
                    "Chromatin Remodeling Atlas",
                    "Carol White",
                    "Detailed study of BRCA1 chromatin dynamics.",
                    new ArrayList<>(List.of("BRCA1")),
                    "http://arxiv.org/abs/2312.11111"));
            return list;
        };

        SearchPaperDataAccessInterface pubmedStub = (query, maxCount) -> {
            ArrayList<SearchedPaper> list = new ArrayList<>();
            // Same paper as arXiv #2 (matched by normalized title), now with publisher DOI & extra gene TP53
            list.add(new SearchedPaper(
                    "10.1016/j.cell.2024.01.005",
                    "BRCA1 and TP53 signaling in breast cancer",
                    "Alice Smith, Bob Jones",
                    "Expanded journal abstract analyzing BRCA1 and TP53 interplay in DNA repair.",
                    new ArrayList<>(Arrays.asList("brca1", "TP53")),
                    "https://pubmed.ncbi.nlm.nih.gov/38000001/"));
            // Same paper as arXiv #3 (matched by normalized DOI)
            list.add(new SearchedPaper(
                    "10.1038/s41586-024-00001",
                    "Chromatin Remodeling Atlas (Published Version)",
                    "Carol White",
                    "Detailed study of BRCA1 chromatin dynamics and RAD51 recruitment.",
                    new ArrayList<>(List.of("RAD51")),
                    "https://pubmed.ncbi.nlm.nih.gov/38000002/"));
            // Unrelated 4th unique paper that should be truncated when maxCount = 2
            list.add(new SearchedPaper(
                    "10.1093/nar/gkae001",
                    "Metabolic Pathways in Yeast",
                    "Dave Green",
                    "Yeast metabolism study.",
                    new ArrayList<>(),
                    "https://pubmed.ncbi.nlm.nih.gov/38000003/"));
            return list;
        };

        RecordingPresenter presenter = new RecordingPresenter();
        SearchPaperInteractor interactor = new SearchPaperInteractor(
                presenter, Arrays.asList(arxivStub, pubmedStub));

        interactor.execute(new SearchPaperInputData("  BRCA1 TP53  ", 2));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);
        assertEquals("BRCA1 TP53", presenter.outputData.getQuery());

        ArrayList<SearchedPaper> results = presenter.outputData.getPapers();
        // 4 unique papers across 6 raw items, truncated to maxCount = 2
        assertEquals(2, results.size());

        // Ranked #1: matches both BRCA1 & TP53 in title, abstract, and genes, and appeared in both sources
        SearchedPaper top = results.get(0);
        assertEquals("10.1016/j.cell.2024.01.005", top.getDOI());
        assertEquals("BRCA1 and TP53 Signaling in Breast Cancer!", top.getTitle());
        assertEquals("Expanded journal abstract analyzing BRCA1 and TP53 interplay in DNA repair.",
                top.getPaperabstract());
        assertEquals(Arrays.asList("BRCA1", "TP53"), top.getGenes());

        // Ranked #2: matches BRCA1 in abstract + genes and appeared in both sources (merged BRCA1 + RAD51)
        SearchedPaper second = results.get(1);
        assertEquals(Arrays.asList("BRCA1", "RAD51"), second.getGenes());
    }

    @Test
    void succeedsWithSurvivingSourceWhenOneDaoFailsAndFailsWhenAllDaosFail() {
        SearchPaperDataAccessInterface failingDao = (query, maxCount) -> {
            throw new IOException("arXiv timeout");
        };

        SearchPaperDataAccessInterface workingDao = (query, maxCount) -> new ArrayList<>(List.of(
                new SearchedPaper(
                        "10.1000/ok",
                        "EGFR Inhibitor Resistance",
                        "Eve Lin",
                        "Study on EGFR.",
                        new ArrayList<>(List.of("EGFR")),
                        "https://pubmed.ncbi.nlm.nih.gov/1/")));

        RecordingPresenter partialPresenter = new RecordingPresenter();
        SearchPaperInteractor resilientInteractor = new SearchPaperInteractor(partialPresenter);
        resilientInteractor.addDataAccessObject(failingDao);
        resilientInteractor.addDataAccessObject(workingDao);

        resilientInteractor.execute(new SearchPaperInputData("EGFR", 5));
        assertNull(partialPresenter.errorMessage);
        assertNotNull(partialPresenter.outputData);
        assertEquals(1, partialPresenter.outputData.getPapers().size());

        RecordingPresenter totalFailPresenter = new RecordingPresenter();
        SearchPaperInteractor allFailingInteractor = new SearchPaperInteractor(
                totalFailPresenter, List.of(failingDao));
        allFailingInteractor.execute(new SearchPaperInputData("EGFR", 5));

        assertNull(totalFailPresenter.outputData);
        assertNotNull(totalFailPresenter.errorMessage);
        assertTrue(totalFailPresenter.errorMessage.contains("arXiv timeout"));
    }

    @Test
    void validatesInputsAndConfiguredSources() {
        RecordingPresenter presenter = new RecordingPresenter();
        SearchPaperInteractor emptyDaoInteractor = new SearchPaperInteractor(presenter);

        emptyDaoInteractor.execute(new SearchPaperInputData("   ", 5));
        assertEquals("Search query cannot be empty.", presenter.errorMessage);

        emptyDaoInteractor.execute(new SearchPaperInputData("BRCA1", 0));
        assertEquals("Maximum paper count must be greater than zero.", presenter.errorMessage);

        emptyDaoInteractor.execute(new SearchPaperInputData("BRCA1", 5));
        assertEquals("No paper data sources are configured.", presenter.errorMessage);
    }

    private static final class RecordingPresenter implements SearchPaperOutputBoundary {
        private SearchPaperOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(SearchPaperOutputData outputData) {
            this.outputData = outputData;
            this.errorMessage = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
            this.outputData = null;
        }
    }
}
