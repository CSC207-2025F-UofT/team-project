package app;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

import data_access.ApiSearchDataAccessObject;
import data_access.FileBookshelfDataAccessObject;
import data_access.InMemoryBookDataAccessObject;
import entity.BookFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_book.AddBookController;
import interface_adapter.add_book.AddBookPresenter;
import interface_adapter.add_book.AddBookViewModel;
import interface_adapter.book_details.BookViewModel;
import interface_adapter.rate_review.RateReviewController;
import interface_adapter.rate_review.RateReviewPresenter;
import interface_adapter.remove_book.RemoveBookViewModel;
import interface_adapter.sort_bookshelf.SortBookshelfViewModel;
import interface_adapter.remove_book.RemoveBookController;
import interface_adapter.remove_book.RemoveBookPresenter;
import interface_adapter.search.SearchController;
import interface_adapter.search.SearchPresenter;
import interface_adapter.search.SearchViewModel;
import interface_adapter.rate_review.ShelvedBookViewModel;
import interface_adapter.sort_bookshelf.SortBookshelfController;
import interface_adapter.sort_bookshelf.SortBookshelfPresenter;
import use_case.add_book.AddBookInputBoundary;
import use_case.add_book.AddBookInteractor;
import use_case.add_book.AddBookOutputBoundary;
import use_case.rate_review.RateReviewInputBoundary;
import use_case.rate_review.RateReviewInteractor;
import use_case.rate_review.RateReviewOutputBoundary;
import use_case.remove_book.RemoveBookInputBoundary;
import use_case.remove_book.RemoveBookInteractor;
import use_case.remove_book.RemoveBookOutputBoundary;
import use_case.search.SearchInputBoundary;
import use_case.search.SearchInteractor;
import use_case.search.SearchOutputBoundary;
import use_case.sort_bookshelf.SortBookshelfInputBoundary;
import use_case.sort_bookshelf.SortBookshelfInteractor;
import use_case.sort_bookshelf.SortBookshelfOutputBoundary;
import view.BookDetailsView;
import view.BookshelfView;
import view.SearchView;
import view.ShelvedBookView;
import view.ViewManager;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final BookFactory bookFactory = new BookFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // set which data access implementation to use, can be any
    // of the classes from the data_access package

    // DAO version using local file storage for the user's bookshelf
    final FileBookshelfDataAccessObject bookDataAccessObject =
            new FileBookshelfDataAccessObject("books.csv");

    // DAO used to look up books (e.g. via an external API) for the search use case
    final ApiSearchDataAccessObject searchDataAccessObject =
            new ApiSearchDataAccessObject();

    final InMemoryBookDataAccessObject inMemoryBookDataAccessObject =
            new InMemoryBookDataAccessObject();

    private BookshelfView bookshelfView;
    private SortBookshelfViewModel sortbookshelfViewModel;
    private SearchView searchView;
    private SearchViewModel searchViewModel;
    private ShelvedBookView shelvedBookView;
    private ShelvedBookViewModel shelvedBookViewModel;
    private BookDetailsView bookDetailsView;

    private final BookViewModel bookViewModel = new BookViewModel();
    private final AddBookViewModel addBookViewModel = new AddBookViewModel();
    private final RemoveBookViewModel removeBookViewModel = new RemoveBookViewModel();

    public AppBuilder() throws IOException {
        cardPanel.setLayout(cardLayout);
    }


    //VIEWS
    /**
     * Adds the Bookshelf View (the main screen) to the application.
     * @return this builder
     */
    public AppBuilder addBookshelfView() {
        sortbookshelfViewModel = new SortBookshelfViewModel();
        bookshelfView = new BookshelfView(sortbookshelfViewModel, viewManagerModel);
        cardPanel.add(bookshelfView, SortBookshelfViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Search View to the application.
     * @return this builder
     */
    public AppBuilder addSearchView() {
        inMemoryBookDataAccessObject = new InMemoryBookDataAccessObject();
        searchViewModel = new SearchViewModel();
        searchView = new SearchView(searchViewModel, bookViewModel, viewManagerModel);
        cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Shelved Book View to the application.
     * @return this builder
     */
    public AppBuilder addShelvedBookView() {
        shelvedBookViewModel = new ShelvedBookViewModel();
        shelvedBookView = new ShelvedBookView(shelvedBookViewModel);   // assign first
        shelvedBookView.setViewManagerModel(viewManagerModel);
        cardPanel.add(shelvedBookView, ShelvedBookViewModel.VIEW_NAME);
        // TEMP: clicking a shelf book opens the shelved book view
//        bookshelfView.setOnBookSelected(id -> {
//            final ShelvedBookState s = shelvedBookViewModel.getState();
//            s.setOpenLibraryID(id);
//            s.setTitle("Fantastic Mr Fox");
//            s.setAuthor("Roald Dahl");
//            s.setIsbn("9780142410349");
//            s.setPublicationYear("1970");
//            s.setDateAdded("25/11/2026");
//            s.setCoverId(8739161);
//            s.setRating(4);
//            shelvedBookViewModel.setState(s);
//            shelvedBookViewModel.notifyStateChanged();
//
//            viewManagerModel.setState(ShelvedBookViewModel.VIEW_NAME);
//            viewManagerModel.notifyViewChanged();
//        });
        return this;
    }

    /**
     * Adds the Book Details View to the application.
     * @return this builder
     */
    public AppBuilder addBookDetailsView() {
        bookDetailsView = new BookDetailsView(bookViewModel, addBookViewModel, viewManagerModel);
        cardPanel.add(bookDetailsView, BookViewModel.VIEW_NAME);
        return this;
    }

    //USE CASES

    /**
     * Adds the Add Book Use Case to the application.
     * @return this builder
     */
    public AppBuilder addAddBookUseCase() {
        final AddBookOutputBoundary addBookOutputBoundary = new AddBookPresenter(addBookViewModel);

        final AddBookInputBoundary addBookInteractor = new AddBookInteractor(
                bookDataAccessObject, addBookOutputBoundary, inMemoryBookDataAccessObject);

        final AddBookController addBookController = new AddBookController(addBookInteractor);
//        searchView.setAddBookController(addBookController);
        bookDetailsView.setAddBookController(addBookController);
        return this;
    }

    /**
     * Adds the Remove Book Use Case to the application.
     * @return this builder
     */
    public AppBuilder addRemoveBookUseCase() {
        final RemoveBookOutputBoundary removeBookOutputBoundary =
                new RemoveBookPresenter(removeBookViewModel);
        final RemoveBookInputBoundary removeBookInteractor = new RemoveBookInteractor(
                bookDataAccessObject, removeBookOutputBoundary);

        final RemoveBookController removeBookController = new RemoveBookController(removeBookInteractor);
        shelvedBookView.setRemoveBookController(removeBookController);
        shelvedBookView.setRemoveBookViewModel(removeBookViewModel);
        return this;
    }

    /**
     * Adds the Search Use Case to the application.
     * @return this builder
     */
    public AppBuilder addSearchUseCase() {
        final SearchOutputBoundary searchOutputBoundary = new SearchPresenter(viewManagerModel,
                searchViewModel);
        final SearchInputBoundary searchInteractor = new SearchInteractor(
                searchDataAccessObject, searchOutputBoundary, inMemoryBookDataAccessObject);

        final SearchController searchController = new SearchController(searchInteractor);
        searchView.setSearchController(searchController);
        return this;
    }

    /**
     * Adds the Rate and Review Use Case to the application.
     * @return this builder
     */
    public AppBuilder addRateReviewUseCase() {
        final RateReviewOutputBoundary rateReviewOutputBoundary =
                new RateReviewPresenter(shelvedBookViewModel);
        final RateReviewInputBoundary rateReviewInteractor =
                new RateReviewInteractor(bookDataAccessObject, rateReviewOutputBoundary);
        final RateReviewController rateReviewController =
                new RateReviewController(rateReviewInteractor);
        shelvedBookView.setRateReviewController(rateReviewController);
        return this;
    }

    /**
     * Adds the Sort Bookshelf Use Case to the application.
     * @return this builder
     */
    public AppBuilder addSortBookshelfUseCase() {
        final SortBookshelfOutputBoundary sortBookshelfOutputBoundary =
                new SortBookshelfPresenter(sortbookshelfViewModel);
        final SortBookshelfInputBoundary sortBookshelfInteractor =
                new SortBookshelfInteractor(bookDataAccessObject, sortBookshelfOutputBoundary);

        final SortBookshelfController sortBookshelfController =
                new SortBookshelfController(sortBookshelfInteractor);
        bookshelfView.setSortController(sortBookshelfController);
        return this;
    }


    // APP
    /**
     * Builds the application window, starting on the Bookshelf View.
     * @return the JFrame for the application
     */
    public JFrame build() {
        final JFrame application = new JFrame("Bookshelf");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(SortBookshelfViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }

}
