package interface_adapter.sort_bookshelf;

import java.util.ArrayList;
import java.util.List;

import use_case.sort_bookshelf.SortOption;

/**
 * The state for the Sort Bookshelf use case: the books to show, in display order,
 * the sort that is applied, and any error message.
 * Each book is stored at the same index across the parallel lists, so the lists
 * must always have the same length.
 * Holds only display data so that it does not depend on the Book entity.
 */
public class SortBookshelfState {
    private List<String> openLibraryIds = new ArrayList<>();
    private List<String> titles = new ArrayList<>();
    private List<String> authors = new ArrayList<>();
    private List<Integer> coverIds = new ArrayList<>();
    private List<Integer> ratings = new ArrayList<>();
    private SortOption sortOption = SortOption.CUSTOM;
    private String error;

    /**
     * Returns the Open Library IDs of the books, in display order.
     * @return the Open Library IDs
     */
    public List<String> getOpenLibraryIds() {
        return openLibraryIds;
    }

    /**
     * Sets the Open Library IDs of the books.
     * @param openLibraryIds the IDs in display order
     */
    public void setOpenLibraryIds(List<String> openLibraryIds) {
        this.openLibraryIds = openLibraryIds;
    }

    /**
     * Returns the titles of the books, in display order.
     * @return the titles
     */
    public List<String> getTitles() {
        return titles;
    }

    /**
     * Sets the titles of the books.
     * @param titles the titles in display order
     */
    public void setTitles(List<String> titles) {
        this.titles = titles;
    }

    /**
     * Returns the authors of the books, in display order.
     * @return the authors
     */
    public List<String> getAuthors() {
        return authors;
    }

    /**
     * Sets the authors of the books.
     * @param authors the authors in display order
     */
    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    /**
     * Returns the cover IDs of the books, in display order.
     * @return the cover IDs, with null where a book has no cover
     */
    public List<Integer> getCoverIds() {
        return coverIds;
    }

    /**
     * Sets the cover IDs of the books.
     * @param coverIds the cover IDs in display order, null where there is no cover
     */
    public void setCoverIds(List<Integer> coverIds) {
        this.coverIds = coverIds;
    }

    /**
     * Returns the ratings of the books, in display order.
     * @return the ratings, with null where a book has not been rated
     */
    public List<Integer> getRatings() {
        return ratings;
    }

    /**
     * Sets the ratings of the books.
     * @param ratings the ratings in display order, null where not rated
     */
    public void setRatings(List<Integer> ratings) {
        this.ratings = ratings;
    }

    /**
     * Returns the sort that is currently applied.
     * @return the current sort option
     */
    public SortOption getSortOption() {
        return sortOption;
    }

    /**
     * Sets the sort that is currently applied.
     * @param sortOption the current sort option
     */
    public void setSortOption(SortOption sortOption) {
        this.sortOption = sortOption;
    }

    /**
     * Returns the error message, if any.
     * @return the error message, or null if there is none
     */
    public String getError() {
        return error;
    }

    /**
     * Sets the error message.
     * @param error the error message, or null to clear it
     */
    public void setError(String error) {
        this.error = error;
    }
}