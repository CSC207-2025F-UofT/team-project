package interface_adapter.search_paper;

import entity.SearchedPaper;
import use_case.search_paper.SearchPaperOutputBoundary;
import use_case.search_paper.SearchPaperOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Presenter translating SearchPaperOutputData into SearchPaperState updates on SearchPaperViewModel.
 */
public class SearchPaperPresenter implements SearchPaperOutputBoundary {
    private final SearchPaperViewModel searchPaperViewModel;

    public SearchPaperPresenter(SearchPaperViewModel searchPaperViewModel) {
        this.searchPaperViewModel = searchPaperViewModel;
    }

    @Override
    public void prepareSuccessView(SearchPaperOutputData outputData) {
        SearchPaperState nextState = new SearchPaperState(searchPaperViewModel.getState());
        String query = outputData.getQuery();
        List<SearchedPaper> papers = outputData.getPapers();

        List<SearchPaperState.PaperEntry> entries = new ArrayList<>(papers.size());
        for (SearchedPaper paper : papers) {
            entries.add(toEntry(paper));
        }

        nextState.setQuery(query);
        nextState.setLoading(false);
        nextState.setErrorMessage(null);
        nextState.setResults(entries);
        if (entries.isEmpty()) {
            nextState.setStatusMessage("No papers found for \"" + query + "\".");
        } else {
            nextState.setStatusMessage(
                    "Showing " + entries.size() + (entries.size() == 1 ? " paper" : " papers")
                            + " for \"" + query + "\".");
        }

        searchPaperViewModel.setState(nextState);
        searchPaperViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        SearchPaperState nextState = new SearchPaperState(searchPaperViewModel.getState());
        nextState.setLoading(false);
        nextState.setErrorMessage(errorMessage);
        nextState.setStatusMessage(errorMessage);

        searchPaperViewModel.setState(nextState);
        searchPaperViewModel.firePropertyChanged();
    }

    private static SearchPaperState.PaperEntry toEntry(SearchedPaper paper) {
        String link = paper.getLink() == null ? "" : paper.getLink();
        String sourceLabel = inferSourceLabel(link);
        return new SearchPaperState.PaperEntry(
                paper.getDOI(),
                paper.getTitle(),
                paper.getAuthors(),
                paper.getPaperabstract(),
                paper.getGenes(),
                link,
                sourceLabel);
    }

    private static String inferSourceLabel(String link) {
        String lower = link.toLowerCase(Locale.ROOT);
        if (lower.contains("arxiv.org")) {
            return "arXiv";
        }
        if (lower.contains("pubmed") || lower.contains("europepmc")) {
            return "PubMed / Europe PMC";
        }
        return "External";
    }
}
