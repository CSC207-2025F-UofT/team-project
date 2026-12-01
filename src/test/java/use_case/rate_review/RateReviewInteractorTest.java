package use_case.rate_review;

import entity.Book;
import entity.Bookshelf;
import entity.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Rate and Review interactor, using a fake DAO and a fake presenter
 * so no file or UI is needed.
 */
class RateReviewInteractorTest {

    private static final String ID = "OL1W";

    private FakeDataAccess dao;
    private FakePresenter presenter;
    private RateReviewInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new FakeDataAccess();
        presenter = new FakePresenter();
        interactor = new RateReviewInteractor(dao, presenter);
    }

    // ---------- success cases ----------

    @Test
    void ratingAndReviewAreSavedToBookshelf() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING, "Loved it"));

        assertNull(presenter.error);
        assertEquals(1, dao.saveCount);
        assertNotNull(book.getReview());
        assertEquals(Integer.valueOf(Review.MAX_RATING), book.getReview().getRating());
        assertEquals("Loved it", book.getReview().getReview());

        assertNotNull(presenter.success);
        assertEquals(ID, presenter.success.getOpenLibraryID());
        assertEquals(Integer.valueOf(Review.MAX_RATING), presenter.success.getRating());
        assertEquals("Loved it", presenter.success.getReview());
    }

    @Test
    void ratingOnlyIsSaved() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, Review.MIN_RATING, null));

        assertNull(presenter.error);
        assertEquals(1, dao.saveCount);
        assertEquals(Integer.valueOf(Review.MIN_RATING), book.getReview().getRating());
        assertEquals(Integer.valueOf(Review.MIN_RATING), presenter.success.getRating());
        assertEquals("", presenter.success.getReview());
    }

    @Test
    void textOnlyReviewIsSaved() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, null, "Great plot"));

        assertNull(presenter.error);
        assertEquals(1, dao.saveCount);
        assertNull(book.getReview().getRating());
        assertEquals("Great plot", book.getReview().getReview());
        assertNull(presenter.success.getRating());
        assertEquals("Great plot", presenter.success.getReview());
    }

    @Test
    void reviewTextIsTrimmed() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING, "   nice   "));

        assertEquals("nice", book.getReview().getReview());
        assertEquals("nice", presenter.success.getReview());
    }

    @Test
    void boundaryRatingsAreAccepted() {
        shelvedBook("A");
        shelvedBook("B");

        interactor.execute(new RateReviewInputData("A", Review.MIN_RATING, ""));
        assertNull(presenter.error);

        interactor.execute(new RateReviewInputData("B", Review.MAX_RATING, ""));
        assertNull(presenter.error);
        assertEquals(2, dao.saveCount);
    }

    @Test
    void newSubmissionReplacesExistingReview() {
        Book book = shelvedBook(ID);
        book.setReview(new Review(ID, Review.MIN_RATING, "meh"));

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING, "changed my mind"));

        assertNull(presenter.error);
        assertEquals(Integer.valueOf(Review.MAX_RATING), book.getReview().getRating());
        assertEquals("changed my mind", book.getReview().getReview());
        assertEquals(1, dao.saveCount);
    }

    @Test
    void nothingEnteredClearsExistingReview() {
        Book book = shelvedBook(ID);
        book.setReview(new Review(ID, Review.MAX_RATING, "good"));

        interactor.execute(new RateReviewInputData(ID, null, ""));

        assertNull(presenter.error);
        assertNull(book.getReview());
        assertEquals(1, dao.saveCount);
        assertNull(presenter.success.getRating());
        assertEquals("", presenter.success.getReview());
    }

    @Test
    void whitespaceOnlyReviewWithNoRatingClearsReview() {
        Book book = shelvedBook(ID);
        book.setReview(new Review(ID, Review.MAX_RATING, "good"));

        interactor.execute(new RateReviewInputData(ID, null, "    "));

        assertNull(presenter.error);
        assertNull(book.getReview());
        assertEquals(1, dao.saveCount);
    }

    // ---------- failure cases ----------

    @Test
    void bookNotOnBookshelfFails() {
        interactor.execute(new RateReviewInputData("MISSING", Review.MAX_RATING, "hi"));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("Add book to bookshelf"));
        assertEquals(0, dao.saveCount);
    }

    @Test
    void unshelvedBookFails() {
        Book book = newBook(ID);
        dao.bookshelf.addBook(book); // on the list but never shelved

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING, "hi"));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertNull(book.getReview());
        assertEquals(0, dao.saveCount);
    }

    @Test
    void ratingBelowMinimumFails() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, Review.MIN_RATING - 1, "hi"));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("Invalid rating"));
        assertNull(book.getReview());
        assertEquals(0, dao.saveCount);
    }

    @Test
    void ratingAboveMaximumFails() {
        Book book = shelvedBook(ID);

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING + 1, "hi"));

        assertNull(presenter.success);
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("Invalid rating"));
        assertNull(book.getReview());
        assertEquals(0, dao.saveCount);
    }

    @Test
    void invalidRatingLeavesExistingReviewUntouched() {
        Book book = shelvedBook(ID);
        Review original = new Review(ID, Review.MAX_RATING, "keep me");
        book.setReview(original);

        interactor.execute(new RateReviewInputData(ID, Review.MAX_RATING + 1, "new"));

        assertSame(original, book.getReview());
        assertEquals(0, dao.saveCount);
    }

    // ---------- helpers ----------

    private static Book newBook(String id) {
        return new Book(id, "Title", "Author", 2000, "isbn", 1);
    }

    private Book shelvedBook(String id) {
        Book book = newBook(id);
        book.setShelved(true);
        dao.bookshelf.addBook(book);
        return book;
    }

    /** In-memory fake of the DAO; counts how many times the bookshelf was saved. */
    private static class FakeDataAccess implements RateReviewDataAccessInterface {
        final Bookshelf bookshelf = new Bookshelf();
        int saveCount = 0;

        @Override
        public Book getBook(String openLibraryID) {
            for (Book book : bookshelf.getBooks()) {
                if (book.getOpenLibraryId().equals(openLibraryID)) {
                    return book;
                }
            }
            return null;
        }

        @Override
        public Bookshelf getBookshelf() {
            return bookshelf;
        }

        @Override
        public void saveBookshelf(Bookshelf bookshelf) {
            saveCount++;
        }
    }

    /** Fake presenter that records what the interactor sent. */
    private static class FakePresenter implements RateReviewOutputBoundary {
        RateReviewOutputData success;
        String error;

        @Override
        public void prepareSuccessView(RateReviewOutputData outputData) {
            this.success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }
}