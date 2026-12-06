package use_case.search_paper;

import entity.SearchedPaper;

import java.util.ArrayList;

public interface SearchPaperDataAccessInterface {
    public ArrayList<SearchedPaper> searchPaper(String query, int maxCount) throws Exception;
}
