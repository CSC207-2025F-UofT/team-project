package app;

import data_access.UserDataAccessObject;
import data_access.FavoriteDataAccessObject;
import data_access.FavoritePosterDataAccessObject;
import entities.Movie;
import interface_adapter.Favorite.FavoriteController;
import interface_adapter.Favorite.FavoritePresenter;
import interface_adapter.Favorite.FavoriteViewModel;
import use_case.Favorite.FavoriteInteractor;
import view.FavoritesPageView;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import entities.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.Login.LoginViewModel;
import interface_adapter.Signup.SignupController;
import interface_adapter.Signup.SignupPresenter;
import interface_adapter.Signup.SignupViewModel;
import use_case.Signup.SignupInteractor;
import use_case.Signup.SignupInputBoundary;
import view.LoginView;
import view.SignupView;
import interface_adapter.LoggedIn.LoggedInViewModel;
import data_access.MovieDataAccessObject;
import interface_adapter.search.*;
import use_case.Search.*;
import view.SearchPageView;
import view.SearchedResultsPageView;
import data_access.GetMovieData;
import data_access.MovieDetailDataAccessObject;
import interface_adapter.Detail.*;
import use_case.Detail.*;
import view.MovieDetailView;
import data_access.WatchlistDataAccessObject;
import entities.WatchlistMovieFactory;
import interface_adapter.ManageWatchlist.*;
import interface_adapter.DisplayWatchlist.*;
import use_case.ManageWatchlist.*;
import use_case.DisplayWatchlist.*;
import view.WatchlistPageView;
import data_access.CommentsAndRatingsDataAccessObject;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsController;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsPresenter;
import interface_adapter.CommentsAndRatings.CommentsAndRatingsViewModel;
import use_case.CommentsAndRatings.CommentsAndRatingsInputBoundary;
import use_case.CommentsAndRatings.CommentsAndRatingsInteractor;
import interface_adapter.Login.LoginController;
import interface_adapter.Login.LoginPresenter;
import use_case.Login.LoginInputBoundary;
import use_case.Login.LoginInteractor;
import interface_adapter.Logout.LogoutController;
import interface_adapter.Logout.LogoutPresenter;
import use_case.Logout.LogoutInputBoundary;
import use_case.Logout.LogoutInteractor;
import view.CommentsAndRatingsView;
import java.io.File;

import javax.swing.*;
import java.awt.*;

/**
 * Assembles Flicksy views, controllers, interactors, presenters, and data access objects
 */

public class AppBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel views = new JPanel(cardLayout);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();

    private final UserDataAccessObject userDataAccess = new UserDataAccessObject();
    private final UserFactory userFactory = new UserFactory();
    private static final String FAVORITES_CARD = "favorites";
    private final Map<Integer, FavoritesPageView.MovieInfo> favoriteMovies = new ConcurrentHashMap<>();
    private MovieDetailDataAccessObject movieDetails;
    private FavoritesPageView favoritesPage;
    private BiFunction<Integer, String, String> addFavorite;
    private SearchedResultsPageView resultView;
    private DetailController movieDetailController;
    private ManageWatchlistController manageWatchlistController;
    private DisplayWatchlistController displayWatchlistController;
    private String watchlistReturnView = SearchBarViewModel.VIEW_NAME;
    private LogoutController logoutController;
    private CommentsAndRatingsController reviewsController;

    //view models
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final SignupViewModel signupViewModel = new SignupViewModel();
    private LoginView loginView;
    private final LoggedInViewModel loggedInViewModel = new LoggedInViewModel();

    /**
     * Creates an AppBuilder and connects navigation to the card layout
     */
    public AppBuilder() {
        viewManagerModel.addListener(() -> {
            cardLayout.show(views, viewManagerModel.getCurrentViewName());
        });
    }

    /**
     * Wires the Signup Use Case and registers its view.
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addSignupUseCase() {
        SignupPresenter presenter = new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        SignupInputBoundary interactor = new SignupInteractor(userDataAccess, presenter, userFactory);
        SignupController controller = new SignupController(interactor);
        SignupView signupView = new SignupView(signupViewModel);
        signupView.setSignupController(controller);
        views.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Creates and registers the Login view
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addLoginView(){
        loginView = new LoginView(loginViewModel, viewManagerModel);
        views.add(loginView,LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * wires the Login Use Case to the login view
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addLoginUseCase(){
        LoginPresenter presenter = new LoginPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
        LoginInputBoundary interactor = new LoginInteractor(userDataAccess, presenter);
        LoginController controller = new LoginController(interactor);
        loginView.setLoginController(controller);
        return this;
    }

    /**
     * wires the Search Use Case and search result views
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addSearchUseCase() {
        //view models
        SearchBarViewModel searchViewModel = new SearchBarViewModel();
        SearchedViewModel searchedViewModel = new SearchedViewModel();

        //data access
        MovieDataAccessObject dataAccess = new MovieDataAccessObject();

        //presenter
        SearchPresenter presenter = new SearchPresenter(viewManagerModel, searchViewModel, searchedViewModel);

        //interactor
        SearchInputBoundary interactor = new SearchInteractor(dataAccess, presenter);

        //controller
        SearchController controller = new SearchController(interactor);

        //homepage
        SearchPageView searchView = new SearchPageView(searchViewModel);
        searchView.setSearchController(controller);
        searchView.onLogout(() -> logoutController.execute());
        searchView.onOpenWatchlist(() -> openWatchlist(SearchBarViewModel.VIEW_NAME));
        searchView.onOpenFavorites(() -> openFavorites(SearchBarViewModel.VIEW_NAME));
        views.add(searchView, SearchBarViewModel.VIEW_NAME);

        //display search result
        searchedViewModel.addListener(() -> {
            if (searchedViewModel.getState().getOutputMovieData() != null) {
                SwingUtilities.invokeLater(() -> {
                    if (resultView != null) {
                        views.remove(resultView);
                    }
                    for (String[] movie : searchedViewModel.getState().getOutputMovieData()) {
                        favoriteMovies.put(Integer.parseInt(movie[3]), new FavoritesPageView.MovieInfo(movie[0], movie[2]));
                    }
                    resultView = SearchedResultsPageView.withFavoriteAction(searchedViewModel, addFavorite);
                    resultView.onLogout(()->logoutController.execute());
                    resultView.onOpenFavorites(() -> openFavorites(SearchedViewModel.VIEW_NAME));
                    resultView.setSearchController(controller);
                    resultView.setMovieDetailController(movieDetailController);
                    resultView.setCommentsAndRatingsController(reviewsController);
                    resultView.setManageWatchlistController(manageWatchlistController);
                    resultView.setUsername(loggedInViewModel.getState().getUsername());
                    resultView.onOpenWatchlist(() -> openWatchlist(SearchedViewModel.VIEW_NAME));

                    views.add(resultView, SearchedViewModel.VIEW_NAME);
                    cardLayout.show(views, SearchedViewModel.VIEW_NAME);

                    views.revalidate();
                    views.repaint();
                });
            }
        }); return this;
    }

    /**
     * Wires Movie Details retrieval and its popup view
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addMovieDetailUseCase(){
        DetailViewModel viewModel = new DetailViewModel();
        DetailPresenter presenter = new DetailPresenter(viewManagerModel, viewModel);
        GetMovieData api = new GetMovieData(System.getenv("TMDB_ACCESS_TOKEN"));
        movieDetails = new MovieDetailDataAccessObject(api);
        DetailInputBoundary interactor = new DetailInteractor(movieDetails, presenter);
        movieDetailController = new DetailController(interactor);

        if (resultView != null) {
            resultView.setMovieDetailController(movieDetailController);
        }

        //movie details popup
        MovieDetailView detailView = new MovieDetailView(viewModel);

        JDialog popup = new JDialog();
        popup.setTitle("Movie Details");
        popup.add(detailView);
        popup.setSize(760, 650);
        popup.setLocationRelativeTo(null);

        //open popup when movie details received
        viewModel.addPropertyChangeListener(e ->{
            popup.setVisible(true);
        });
        return this;
    }

    /**
     * Wires add, view and remove actions to the logged-in account and shared favorites store.
     *
     * @return this builder
     */
    public AppBuilder addFavoriteUseCase() {
        Path file = Path.of(System.getProperty("user.home"), ".flicksy", "favorites.json");
        FavoriteDataAccessObject favorites = new FavoriteDataAccessObject(file.toString());
        FavoriteViewModel model = new FavoriteViewModel();
        FavoriteController controller = new FavoriteController(
                new FavoriteInteractor(favorites, new FavoritePresenter(model)));
        addFavorite = (movieId, title) -> {
            controller.addFavorite(loggedInViewModel.getState().getUsername(), movieId, title);
            return model.getState().getMessage();
        };
        FavoritePosterDataAccessObject favoritePosters = new FavoritePosterDataAccessObject(
                System.getenv("TMDB_ACCESS_TOKEN"));
        favoritesPage = new FavoritesPageView(favorites::getFavoriteMovieIds,
                id -> {
                    Movie movie = favoritePosters.getMovieById(id);
                    if (movie == null) {
                        return favoriteMovies.get(id);
                    }
                    FavoritesPageView.MovieInfo fresh = new FavoritesPageView.MovieInfo(
                            movie.getName(), movie.getPosterPath());
                    favoriteMovies.put(id, fresh);
                    return fresh;
                }, favorites::removeWithUndo);
        views.add(favoritesPage, FAVORITES_CARD);
        return this;
    }

    /**
     * Refreshes the gallery and remembers where the Back button should return.
     *
     * @param previousCard name of the card to show when the user returns
     */
    private void openFavorites(String previousCard) {
        if (favoritesPage != null) {
            favoritesPage.open(loggedInViewModel.getState().getUsername(),
                    () -> cardLayout.show(views, previousCard));
            cardLayout.show(views, FAVORITES_CARD);
        }
    }

    /**
     * Wires the Display Watchlist and Manage Watchlist Use Cases
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addWatchlistUseCases() {
        File file = new File(System.getProperty("user.home"), ".flicksy/watchlist.json");
        file.getParentFile().mkdirs();
        WatchlistDataAccessObject dataAccess = new WatchlistDataAccessObject(file.getPath());

        //display watchlist
        DisplayWatchlistViewModel displayWatchlistViewModel = new DisplayWatchlistViewModel();
        DisplayWatchlistOutputBoundary displayPresenter = new DisplayWatchlistPresenter(displayWatchlistViewModel);
        DisplayWatchlistInputBoundary displayInteractor = new DisplayWatchlistInteractor(dataAccess, displayPresenter);
        displayWatchlistController = new DisplayWatchlistController(displayInteractor);

        WatchlistPageView watchlistView = new WatchlistPageView(displayWatchlistViewModel);
        watchlistView.setDisplayWatchlistController(displayWatchlistController);

        //page + back button
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> cardLayout.show(views, watchlistReturnView));
        JPanel watchlistPage = new JPanel(new BorderLayout());
        watchlistPage.add(backButton, BorderLayout.NORTH);
        watchlistPage.add(watchlistView, BorderLayout.CENTER);
        views.add(watchlistPage, DisplayWatchlistViewModel.VIEW_NAME);

        //manage watchlist (add + remove)
        ManageWatchlistViewModel manageViewModel = new ManageWatchlistViewModel();
        ManageWatchlistOutputBoundary managePresenter = new ManageWatchlistPresenter(manageViewModel);
        ManageWatchlistInputBoundary manageInteractor =
                new ManageWatchlistInteractor(dataAccess, managePresenter, new WatchlistMovieFactory());
        manageWatchlistController = new ManageWatchlistController(manageInteractor);
        watchlistView.setManageWatchlistController(manageWatchlistController);

        //show confirmation / error after "Add to Watchlist" or "Remove" is clicked
        manageViewModel.addListener(state -> JOptionPane.showMessageDialog(views, state.getMessage(),
                "Watchlist", state.isSuccess()
                        ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE));
        return this;
    }

    //open watchlist page for the logged-in user
    private void openWatchlist(String returnView) {
        if (displayWatchlistController == null) {
            return;
        }
        watchlistReturnView = returnView;
        displayWatchlistController.execute(loggedInViewModel.getState().getUsername());
        cardLayout.show(views, DisplayWatchlistViewModel.VIEW_NAME);
    }

    /**
     * Wires the Logout Use Case and stores its controller
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addLogoutUseCase(){
        LogoutPresenter presenter = new LogoutPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
        LogoutInputBoundary interactor = new LogoutInteractor(userDataAccess, presenter);
        logoutController = new LogoutController(interactor);
        return this;
    }

    /**
     * Wires the Reviews Use Case and its popup view
     * @return this builder for chaining additional configuration methods
     */
    public AppBuilder addCommentsAndRatingsUseCase(){
        CommentsAndRatingsViewModel viewModel = new CommentsAndRatingsViewModel();
        CommentsAndRatingsPresenter presenter = new CommentsAndRatingsPresenter(viewModel);
        GetMovieData api = new GetMovieData(System.getenv("TMDB_ACCESS_TOKEN"));
        CommentsAndRatingsDataAccessObject dataAccess = new CommentsAndRatingsDataAccessObject(api);

        CommentsAndRatingsInputBoundary interactor = new CommentsAndRatingsInteractor(dataAccess, presenter);
        reviewsController = new CommentsAndRatingsController(interactor);
        CommentsAndRatingsView reviewsView = new CommentsAndRatingsView(viewModel, reviewsController);

        //reviews pop up
        JDialog popup = new JDialog();
        popup.setTitle("Movie Reviews");
        popup.add(reviewsView);

        popup.setSize(1000,700);
        popup.setLocationRelativeTo(null);

        //show popup when reviews are updated
        viewModel.addListener(() -> {popup.setVisible(true);
        });
        return this;
    }

    /**
     * Builds the main Flicksy application window and selects the initial ciew
     * @return the assembled main application frame
     */
    public JFrame build(){
        JFrame application = new JFrame("Flicksy Search");
        application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        application.setContentPane(views);
        application.setSize(1000,700);
        application.setLocationRelativeTo(null);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
