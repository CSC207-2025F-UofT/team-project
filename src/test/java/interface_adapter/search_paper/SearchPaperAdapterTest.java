package interface_adapter.search_paper;

import entity.SearchedPaper;
import org.junit.jupiter.api.Test;
import use_case.search_paper.SearchPaperInputData;
import use_case.search_paper.SearchPaperOutputData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPaperAdapterTest {

    @Test
    void controllerForwardsQueryAndMaxCountToInputBoundary() {
        List<SearchPaperInputData> captured = new ArrayList<>();
        SearchPaperController controller = new SearchPaperController(captured::add);

        controller.execute("BRCA1");
        controller.execute("TP53", 25);

        assertEquals(2, captured.size());
        assertEquals("BRCA1", captured.get(0).getQuery());
        assertEquals(SearchPaperInputData.DEFAULT_MAX_COUNT, captured.get(0).getMaxCount());
        assertEquals("TP53", captured.get(1).getQuery());
        assertEquals(25, captured.get(1).getMaxCount());
    }

    @Test
    void presenterPopulatesViewModelStateAndFiresPropertyChange() {
        SearchPaperViewModel viewModel = new SearchPaperViewModel();
        AtomicInteger eventCount = new AtomicInteger(0);
        viewModel.addPropertyChangeListener(evt -> eventCount.incrementAndGet());

        SearchPaperPresenter presenter = new SearchPaperPresenter(viewModel);

        ArrayList<SearchedPaper> papers = new ArrayList<>(Arrays.asList(
                new SearchedPaper(
                        "",
                        "Deep Learning in Genomics",
                        "Alice Chen",
                        "arXiv abstract.",
                        new ArrayList<>(List.of("BRCA1")),
                        "http://arxiv.org/abs/2401.12345"),
                new SearchedPaper(
                        "10.1016/j.cell.2024.01.005",
                        "TP53 Repair Mechanisms",
                        "Bob Lee",
                        "PubMed abstract.",
                        new ArrayList<>(Arrays.asList("TP53", "BRCA1")),
                        "https://pubmed.ncbi.nlm.nih.gov/38000001/")));

        presenter.prepareSuccessView(new SearchPaperOutputData("BRCA1", papers));

        assertEquals(1, eventCount.get());
        SearchPaperState state = viewModel.getState();
        assertFalse(state.isLoading());
        assertNull(state.getErrorMessage());
        assertEquals("BRCA1", state.getQuery());
        assertTrue(state.getStatusMessage().contains("Showing 2 papers"));
        assertEquals(2, state.getResults().size());
        assertEquals("arXiv", state.getResults().get(0).getSourceLabel());
        assertEquals("PubMed / Europe PMC", state.getResults().get(1).getSourceLabel());

        presenter.prepareFailView("Search query cannot be empty.");
        assertEquals(2, eventCount.get());
        assertEquals("Search query cannot be empty.", viewModel.getState().getErrorMessage());
        assertFalse(viewModel.getState().isLoading());
    }
}
