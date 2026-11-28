package use_case.sort_bookshelf;

/**
 * The data for one book in the sorted bookshelf.
 * Holds only strings and numbers so the output does not depend on the Book entity.
 */
public class SortedBookData {
    private final String openLibraryId;
    private final String title;
    private final String author;
    private final Integer coverId;
    private final Integer rating;

    /**
     * Creates the data for one book.
     * @param openLibraryId the book's Open Library ID
     * @param title the book's title, or null if unknown
     * @param author the book's author, or null if unknown
     * @param coverId the Open Library cover ID, or null if there is no cover
     * @param rating the book's rating, or null if it has not been rated
     */
    public SortedBookData(String openLibraryId, String title, String author,
                          Integer coverId, Integer rating) {
        this.openLibraryId = openLibraryId;
        this.title = title;
        this.author = author;
        this.coverId = coverId;
        this.rating = rating;
    }

    /**
     * Returns the book's Open Library ID.
     * @return the Open Library ID
     */
    public String getOpenLibraryId() {
        return openLibraryId;
    }

    /**
     * Returns the book's title.
     * @return the title, or null if unknown
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the book's author.
     * @return the author, or null if unknown
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Returns the Open Library cover ID.
     * @return the cover ID, or null if there is no cover
     */
    public Integer getCoverId() {
        return coverId;
    }

    /**
     * Returns the book's rating.
     * @return the rating, or null if it has not been rated
     */
    public Integer getRating() {
        return rating;
    }
}