package interface_adapter.sort_bookshelf;

/**
 * The display data for one book on the bookshelf.
 * Holds only strings and numbers so the view does not depend on the Book entity.
 */
public class BookshelfItem {
    private final String openLibraryId;
    private final String title;
    private final String author;
    private final Integer coverId;
    private final Integer rating;

    /**
     * Creates the display data for one book.
     * @param openLibraryId the book's Open Library ID
     * @param title the book's title
     * @param author the book's author
     * @param coverId the Open Library cover ID, or null if there is no cover
     * @param rating the book's rating, or null if it has not been rated
     */
    public BookshelfItem(String openLibraryId, String title, String author,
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
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the book's author.
     * @return the author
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