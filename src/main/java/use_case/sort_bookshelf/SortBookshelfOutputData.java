package use_case.sort_bookshelf;

import java.util.List;

/**
 * The output data for the Sort Bookshelf use case.
 * The books are in display order, with each book stored at the same index
 * across the parallel lists, so the lists always have the same length.
 */
public class SortBookshelfOutputData {
    private final List<String> openLibraryIds;
    private final List<String> titles;
    private final List<String> authors;
    private final List<Integer> coverIds;
    private final List<Integer> ratings;
    private final SortOption sortOption;

    /**
     * Creates the output data.
     * @param openLibraryIds the Open Library IDs in display order
     * @param titles the titles in display order, null where unknown
     * @param authors the authors in display order, null where unknown
     * @param coverIds the cover IDs in display order, null where there is no cover
     * @param ratings the ratings in display order, null where not rated
     * @param sortOption the sort that was applied
     */
    public SortBookshelfOutputData(List<String> openLibraryIds, List<String> titles,
                                   List<String> authors, List<Integer> coverIds,
                                   List<Integer> ratings, SortOption sortOption) {
        this.openLibraryIds = openLibraryIds;
        this.titles = titles;
        this.authors = authors;
        this.coverIds = coverIds;
        this.ratings = ratings;
        this.sortOption = sortOption;
    }

    /**
     * Returns the Open Library IDs in display order.
     * @return the Open Library IDs
     */
    public List<String> getOpenLibraryIds() {
        return openLibraryIds;
    }

    /**
     * Returns the titles in display order.
     * @return the titles, null where unknown
     */
    public List<String> getTitles() {
        return titles;
    }

    /**
     * Returns the authors in display order.
     * @return the authors, null where unknown
     */
    public List<String> getAuthors() {
        return authors;
    }

    /**
     * Returns the cover IDs in display order.
     * @return the cover IDs, null where there is no cover
     */
    public List<Integer> getCoverIds() {
        return coverIds;
    }

    /**
     * Returns the ratings in display order.
     * @return the ratings, null where not rated
     */
    public List<Integer> getRatings() {
        return ratings;
    }

    /**
     * Returns the sort that was applied.
     * @return the applied sort option
     */
    public SortOption getSortOption() {
        return sortOption;
    }
}