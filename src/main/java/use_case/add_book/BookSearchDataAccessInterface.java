package use_case.add_book;

import entity.Book;

import java.util.List;

/**
 * Data access interface for retrieving books
 * that have previously been searched.
 */
public interface BookSearchDataAccessInterface {

    /**
     * Retrieves a previously searched book.
     *
     * @param openLibraryID the book to retrieve, identified by its Open Library ID
     * @return the stored book, or null if it does not exist
     */
    Book getBook(String openLibraryID);

    /**
     * Save a book from the Search Interactor.
     * @param results the books to store
     */
    void saveSearchResults(List<Book> results);
}