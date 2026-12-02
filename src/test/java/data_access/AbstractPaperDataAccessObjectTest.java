package data_access;

import entity.SearchedPaper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbstractPaperDataAccessObjectTest {

    @Test
    void templateMethodExecutesStepsInOrderAndExtractsDeduplicatedGenes() throws Exception {
        List<String> stepOrder = new ArrayList<>();

        AbstractPaperDataAccessObject stubDao = new AbstractPaperDataAccessObject() {
            @Override
            protected List<SearchedPaper> fetchRawPapers(String cleanQuery, int maxCount) {
                stepOrder.add("fetchRawPapers:" + cleanQuery + ":" + maxCount);
                List<SearchedPaper> raw = new ArrayList<>();
                raw.add(new SearchedPaper(
                        "10.1000/test1",
                        "TP53 and EGFR crosstalk in lung adenocarcinoma",
                        "Jane Doe",
                        "We analyzed BRCA1, tp53, and KRAS mutations across cohorts.",
                        new ArrayList<>(),
                        "https://example.org/1"));
                raw.add(new SearchedPaper(
                        "10.1000/test2",
                        "Extra paper beyond maxCount",
                        "John Roe",
                        "Mentions SOX2 expression.",
                        new ArrayList<>(),
                        "https://example.org/2"));
                return raw;
            }

            @Override
            protected void enrichWithSourceAnnotations(List<SearchedPaper> papers) {
                stepOrder.add("enrichWithSourceAnnotations");
                papers.get(0).getGenes().add("tp53");
            }
        };

        ArrayList<SearchedPaper> results = stubDao.searchPaper("  TP53  ", 1);

        assertEquals(Arrays.asList("fetchRawPapers:TP53:1", "enrichWithSourceAnnotations"), stepOrder);
        assertEquals(1, results.size());
        assertEquals(Arrays.asList("tp53", "BRCA1", "EGFR", "KRAS"), results.get(0).getGenes());
    }

    @Test
    void templateMethodShortCircuitsOnInvalidInputs() throws Exception {
        List<String> calls = new ArrayList<>();
        AbstractPaperDataAccessObject stubDao = new AbstractPaperDataAccessObject() {
            @Override
            protected List<SearchedPaper> fetchRawPapers(String cleanQuery, int maxCount) {
                calls.add(cleanQuery);
                return new ArrayList<>();
            }
        };

        assertTrue(stubDao.searchPaper(null, 5).isEmpty());
        assertTrue(stubDao.searchPaper("   ", 5).isEmpty());
        assertTrue(stubDao.searchPaper("BRCA1", 0).isEmpty());
        assertTrue(calls.isEmpty());
    }
}
