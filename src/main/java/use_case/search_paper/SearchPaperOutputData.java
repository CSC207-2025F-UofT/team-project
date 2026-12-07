package use_case.search_paper;

import entity.SearchedPaper;

import java.util.ArrayList;

public class SearchPaperOutputData {
    private final String query;
    private final ArrayList<SearchedPaper> papers;

    public SearchPaperOutputData(String query, ArrayList<SearchedPaper> papers) {
        this.query = query;
        this.papers = papers == null ? new ArrayList<>() : new ArrayList<>(papers);
    }

    public String getQuery() {
        return query;
    }

    public ArrayList<SearchedPaper> getPapers() {
        return new ArrayList<>(papers);
    }
}
