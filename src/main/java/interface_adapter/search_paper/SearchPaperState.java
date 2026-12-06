package interface_adapter.search_paper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * View state for the Search Paper screen, decoupling the Swing View from domain Entities.
 */
public class SearchPaperState {
    private String query = "";
    private int maxCount = 10;
    private boolean loading = false;
    private String errorMessage = null;
    private String statusMessage = "Enter a gene, keyword, or paper title to search arXiv and Europe PMC.";
    private List<PaperEntry> results = new ArrayList<>();

    public SearchPaperState() {
    }

    public SearchPaperState(SearchPaperState copy) {
        this.query = copy.query;
        this.maxCount = copy.maxCount;
        this.loading = copy.loading;
        this.errorMessage = copy.errorMessage;
        this.statusMessage = copy.statusMessage;
        this.results = new ArrayList<>(copy.results);
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query == null ? "" : query;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    public boolean isLoading() {
        return loading;
    }

    public void setLoading(boolean loading) {
        this.loading = loading;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage == null ? "" : statusMessage;
    }

    public List<PaperEntry> getResults() {
        return Collections.unmodifiableList(results);
    }

    public void setResults(List<PaperEntry> results) {
        this.results = results == null ? new ArrayList<>() : new ArrayList<>(results);
    }

    /**
     * Immutable view-layer DTO representing one paper row/detail card in the UI.
     */
    public static final class PaperEntry {
        private final String doi;
        private final String title;
        private final String authors;
        private final String paperAbstract;
        private final List<String> genes;
        private final String link;
        private final String sourceLabel;

        public PaperEntry(
                String doi,
                String title,
                String authors,
                String paperAbstract,
                List<String> genes,
                String link,
                String sourceLabel) {
            this.doi = doi == null ? "" : doi;
            this.title = title == null || title.isEmpty() ? "(Untitled Paper)" : title;
            this.authors = authors == null ? "" : authors;
            this.paperAbstract = paperAbstract == null ? "" : paperAbstract;
            this.genes = genes == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(genes));
            this.link = link == null ? "" : link;
            this.sourceLabel = sourceLabel == null ? "" : sourceLabel;
        }

        public String getDoi() {
            return doi;
        }

        public String getTitle() {
            return title;
        }

        public String getAuthors() {
            return authors;
        }

        public String getPaperAbstract() {
            return paperAbstract;
        }

        public List<String> getGenes() {
            return genes;
        }

        public String getLink() {
            return link;
        }

        public String getSourceLabel() {
            return sourceLabel;
        }
    }
}
