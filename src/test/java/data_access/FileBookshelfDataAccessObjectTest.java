package data_access;

import entity.Book;
import entity.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that ratings and reviews saved through the file DAO survive a reload,
 * i.e. a new DAO created on the same file (simulating an app restart).
 */
class FileBookshelfDataAccessObjectTest {

    private static final String ID = "OL1W";

    @TempDir
    Path tempDir;

    private Path file;

    @BeforeEach
    void setUp() {
        file = tempDir.resolve("bookshelf.json");
    }

    @Test
    void missingFileStartsWithEmptyBookshelf() throws IOException {
        FileBookshelfDataAccessObject dao = new FileBookshelfDataAccessObject(file.toString());

        assertTrue(dao.getBookshelf().getBooks().isEmpty());
        assertFalse(Files.exists(file), "file should only be created on first save");
    }

    @Test
    void saveBookshelfCreatesFile() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();

        assertTrue(Files.exists(file));
        assertNotNull(dao.getBook(ID));
    }

    @Test
    void ratingAndReviewPersistAfterReload() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();

        dao.getBook(ID).setReview(new Review(ID, Review.MAX_RATING, "Loved it"));
        dao.saveBookshelf(dao.getBookshelf());

        Book reloaded = reload().getBook(ID);
        assertNotNull(reloaded.getReview());
        assertEquals(Integer.valueOf(Review.MAX_RATING), reloaded.getReview().getRating());
        assertEquals("Loved it", reloaded.getReview().getReview());
    }

    @Test
    void ratingOnlyPersistsAfterReload() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();

        dao.getBook(ID).setReview(new Review(ID, Review.MIN_RATING, ""));
        dao.saveBookshelf(dao.getBookshelf());

        Book reloaded = reload().getBook(ID);
        assertNotNull(reloaded.getReview());
        assertEquals(Integer.valueOf(Review.MIN_RATING), reloaded.getReview().getRating());
    }

    /** Fails until fromJson creates a review when only text was saved. */
    @Test
    void textOnlyReviewPersistsAfterReload() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();

        dao.getBook(ID).setReview(new Review(ID, null, "Great plot"));
        dao.saveBookshelf(dao.getBookshelf());

        Book reloaded = reload().getBook(ID);
        assertNotNull(reloaded.getReview(), "text-only review was lost on reload");
        assertNull(reloaded.getReview().getRating());
        assertEquals("Great plot", reloaded.getReview().getReview());
    }

    @Test
    void clearedReviewStaysClearedAfterReload() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();
        dao.getBook(ID).setReview(new Review(ID, Review.MAX_RATING, "good"));
        dao.saveBookshelf(dao.getBookshelf());

        dao.getBook(ID).setReview(null);
        dao.saveBookshelf(dao.getBookshelf());

        assertNull(reload().getBook(ID).getReview());
    }

    @Test
    void replacedReviewIsTheOneReloaded() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();
        dao.getBook(ID).setReview(new Review(ID, Review.MIN_RATING, "meh"));
        dao.saveBookshelf(dao.getBookshelf());

        dao.getBook(ID).setReview(new Review(ID, Review.MAX_RATING, "changed my mind"));
        dao.saveBookshelf(dao.getBookshelf());

        Review reloaded = reload().getBook(ID).getReview();
        assertEquals(Integer.valueOf(Review.MAX_RATING), reloaded.getRating());
        assertEquals("changed my mind", reloaded.getReview());
    }

    @Test
    void reviewingOneBookDoesNotAffectAnother() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();
        Book other = new Book("OL2W", "Other", "Someone", 1999, null, null);
        other.setShelved(true);
        dao.getBookshelf().addBook(other);
        dao.saveBookshelf(dao.getBookshelf());

        dao.getBook(ID).setReview(new Review(ID, Review.MAX_RATING, "good"));
        dao.saveBookshelf(dao.getBookshelf());

        FileBookshelfDataAccessObject reloaded = reload();
        assertNotNull(reloaded.getBook(ID).getReview());
        assertNull(reloaded.getBook("OL2W").getReview());
        assertEquals(2, reloaded.getBookshelf().getBooks().size());
    }

    @Test
    void reviewingKeepsDateAddedAndShelvedFlag() throws IOException {
        FileBookshelfDataAccessObject dao = daoWithShelvedBook();
        Book original = dao.getBook(ID);

        original.setReview(new Review(ID, Review.MAX_RATING, "good"));
        dao.saveBookshelf(dao.getBookshelf());

        Book reloaded = reload().getBook(ID);
        assertTrue(reloaded.isShelved());
        assertEquals(original.getDateAdded(), reloaded.getDateAdded());
    }

    // ---------- helpers ----------

    /** Creates a DAO on the temp file holding one shelved book with no review, and saves it. */
    private FileBookshelfDataAccessObject daoWithShelvedBook() throws IOException {
        FileBookshelfDataAccessObject dao = new FileBookshelfDataAccessObject(file.toString());
        Book book = new Book(ID, "Title", "Author", 2000, "isbn", 1);
        book.setShelved(true);
        dao.getBookshelf().addBook(book);
        dao.saveBookshelf(dao.getBookshelf());
        return dao;
    }

    /** A fresh DAO on the same file, as if the app had been restarted. */
    private FileBookshelfDataAccessObject reload() throws IOException {
        return new FileBookshelfDataAccessObject(file.toString());
    }
}