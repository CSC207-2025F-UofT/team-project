//package app;
//import data_access.GetMovieData;
//import java.io.IOException;
//
//public class Main {
//    public static void main(String[] args){
//        //Read TMDB token from Intellij
//        String token = System.getenv("TMDB_ACCESS_TOKEN");
//        //Create the shared API client
//        GetMovieData apiClient = new GetMovieData(token);
//
//        try{
//            String result = apiClient.get("search/movie?query=Interstellar");
//            System.out.println(result);
//        } catch (IOException e){
//            System.out.println(e.getMessage());
//        }
//    }
//}
//
package app;

import data_access.FavoriteDataAccessObject;
import data_access.FavoritePosterDataAccessObject;
import data_access.GetMovieData;
import data_access.MovieDataAccessObject;
import data_access.MovieDetailDataAccessObject;
import data_access.WatchlistDataAccessObject;
import entity.Movie;
import entity.WatchlistMovieFactory;
import interface_adapter.AddToWatchlist.AddToWatchlistController;
import interface_adapter.AddToWatchlist.AddToWatchlistPresenter;
import interface_adapter.AddToWatchlist.AddToWatchlistViewModel;
import interface_adapter.Favorite.FavoriteController;
import interface_adapter.Favorite.FavoritePresenter;
import interface_adapter.Favorite.FavoriteViewModel;
import interface_adapter.MovieDetail.MovieDetailController;
import interface_adapter.MovieDetail.MovieDetailPresenter;
import interface_adapter.MovieDetail.MovieDetailViewModel;
import interface_adapter.Search.SearchBarViewModel;
import interface_adapter.Search.SearchController;
import interface_adapter.Search.SearchPresenter;
import interface_adapter.Search.SearchedViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewWatchlist.ViewWatchlistController;
import interface_adapter.ViewWatchlist.ViewWatchlistPresenter;
import interface_adapter.ViewWatchlist.WatchlistViewModel;
import user_case.AddToWatchlist.AddToWatchlistInteractor;
import user_case.Favorite.FavoriteInteractor;
import user_case.MovieDetail.MovieDetailInputBoundary;
import user_case.MovieDetail.MovieDetailInteractor;
import user_case.Search.SearchInputBoundary;
import user_case.Search.SearchInteractor;
import user_case.ViewWatchlist.ViewWatchlistInteractor;
import view.FavoritesPageView;
import view.MovieDetailView;
import view.SearchPageView;
import view.SearchedResultsPageView;
import view.WatchlistPageView;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // Create the application window
            JFrame application = new JFrame("Flicksy");
            application.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Create CardLayout for switching views
            CardLayout cardLayout = new CardLayout();
            JPanel views = new JPanel(cardLayout);

            application.add(views, BorderLayout.CENTER);

            FavoriteViewModel favoriteModel = new FavoriteViewModel();
            Path favoritesFile = Path.of(System.getProperty("user.home"), ".flicksy", "favorites.json");
            FavoriteDataAccessObject favoritesDao = new FavoriteDataAccessObject(favoritesFile.toString());
            Map<Integer, FavoritesPageView.MovieInfo> favoriteMovies = new ConcurrentHashMap<>();
            String token = System.getenv("token");
            String tmdbToken = System.getenv("TMDB_ACCESS_TOKEN");
            String effectiveToken = (tmdbToken != null && !tmdbToken.isBlank()) ? tmdbToken : token;

            FavoritePosterDataAccessObject favoritePosters = new FavoritePosterDataAccessObject(effectiveToken);
            FavoritesPageView favoritesPage = new FavoritesPageView(favoritesDao::getFavoriteMovieIds,
                    id -> {
                        Movie movie = favoritePosters.getMovieById(id);
                        if (movie == null) {
                            return favoriteMovies.get(id);
                        }
                        FavoritesPageView.MovieInfo fresh = new FavoritesPageView.MovieInfo(
                                movie.getName(), movie.getPosterPath());
                        favoriteMovies.put(id, fresh);
                        return fresh;
                    }, favoritesDao::removeFavorite);
            FavoriteController favoriteController = new FavoriteController(new FavoriteInteractor(
                    favoritesDao, new FavoritePresenter(favoriteModel)));

            // Watchlist (add + view), saved in ~/.flicksy/watchlist.json
            Path watchlistFile = Path.of(System.getProperty("user.home"), ".flicksy", "watchlist.json");
            watchlistFile.getParent().toFile().mkdirs();
            WatchlistDataAccessObject watchlistDao = new WatchlistDataAccessObject(watchlistFile.toString());
            String envUser = System.getenv("FLICKSY_USERNAME");
            String watchlistUser = envUser == null || envUser.isBlank() ? "guest" : envUser;

            WatchlistViewModel watchlistViewModel = new WatchlistViewModel();
            ViewWatchlistController viewWatchlistController = new ViewWatchlistController(
                    new ViewWatchlistInteractor(watchlistDao, new ViewWatchlistPresenter(watchlistViewModel)));
            WatchlistPageView watchlistView = new WatchlistPageView(watchlistViewModel);
            watchlistView.setViewWatchlistController(viewWatchlistController);

            AddToWatchlistViewModel addToWatchlistViewModel = new AddToWatchlistViewModel();
            AddToWatchlistController addToWatchlistController = new AddToWatchlistController(
                    new AddToWatchlistInteractor(watchlistDao,
                            new AddToWatchlistPresenter(addToWatchlistViewModel), new WatchlistMovieFactory()));
            addToWatchlistViewModel.addListener(state -> JOptionPane.showMessageDialog(views, state.getMessage(),
                    "Watchlist", state.isSuccess()
                            ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE));

            // Create the ViewModels
            SearchBarViewModel searchBarViewModel = new SearchBarViewModel();
            SearchedViewModel searchedViewModel = new SearchedViewModel();
            ViewManagerModel viewManagerModel = new ViewManagerModel();

            // Search use case
            MovieDataAccessObject searchDataAccessObject = new MovieDataAccessObject();
            SearchPresenter searchPresenter = new SearchPresenter(viewManagerModel,
                    searchBarViewModel,
                    searchedViewModel);
            SearchInputBoundary searchInteractor = new SearchInteractor(
                    searchDataAccessObject,
                    searchPresenter);
            SearchController searchController = new SearchController(searchInteractor);

            // Movie Detail use case (details + poster + Netflix link + 2 similar movies)
            MovieDetailViewModel movieDetailViewModel = new MovieDetailViewModel();
            MovieDetailPresenter movieDetailPresenter = new MovieDetailPresenter(viewManagerModel, movieDetailViewModel);
            MovieDetailDataAccessObject movieDetailDao = new MovieDetailDataAccessObject(new GetMovieData(effectiveToken));
            MovieDetailInputBoundary movieDetailInteractor = new MovieDetailInteractor(movieDetailDao, movieDetailPresenter);
            MovieDetailController movieDetailController = new MovieDetailController(movieDetailInteractor);

            MovieDetailView movieDetailView = new MovieDetailView(movieDetailViewModel);
            movieDetailView.setController(movieDetailController);
            JDialog movieDetailDialog = new JDialog(application, "Movie Details", false);
            movieDetailDialog.add(movieDetailView);
            movieDetailDialog.setSize(760, 650);
            movieDetailDialog.setLocationRelativeTo(application);
            movieDetailViewModel.addPropertyChangeListener(evt ->
                    SwingUtilities.invokeLater(() -> movieDetailDialog.setVisible(true)));

            // Create the initial search page
            SearchPageView searchPageView = new SearchPageView(searchBarViewModel);
            searchPageView.setSearchController(searchController);

            // Add the search page to CardLayout
            views.add(searchPageView, "search");
            views.add(favoritesPage, "favorites");
            java.util.function.Consumer<String> openFavorites = previous -> {
                favoritesPage.open(System.getenv("FLICKSY_USERNAME"), () -> cardLayout.show(views, previous));
                cardLayout.show(views, "favorites");
            };
            searchPageView.onOpenFavorites(() -> openFavorites.accept("search"));

            // Watchlist page with a Back button to the previous page
            String[] watchlistReturnView = {"search"};
            JButton watchlistBack = new JButton("Back");
            watchlistBack.addActionListener(e -> cardLayout.show(views, watchlistReturnView[0]));
            JPanel watchlistPage = new JPanel(new BorderLayout());
            watchlistPage.add(watchlistBack, BorderLayout.NORTH);
            watchlistPage.add(watchlistView, BorderLayout.CENTER);
            views.add(watchlistPage, WatchlistViewModel.VIEW_NAME);
            java.util.function.Consumer<String> openWatchlist = previous -> {
                watchlistReturnView[0] = previous;
                viewWatchlistController.execute(watchlistUser);
                cardLayout.show(views, WatchlistViewModel.VIEW_NAME);
            };
            searchPageView.onOpenWatchlist(() -> openWatchlist.accept("search"));

            // Listen for changes to the searched ViewModel
            searchedViewModel.addListener(() -> {

                if (searchedViewModel.getState()
                        .getOutputMovieData() != null) {

                    SwingUtilities.invokeLater(() -> {

                        // Remove the previous results page
                        for (Component component : views.getComponents()) {
                            if (component instanceof SearchedResultsPageView) {
                                views.remove(component);
                            }
                        }

                        for (String[] row : searchedViewModel.getState().getOutputMovieData()) {
                            favoriteMovies.put(Integer.parseInt(row[3]), new FavoritesPageView.MovieInfo(row[0], row[2]));
                        }

                        // Create the results page using returned movie data
                        SearchedResultsPageView searchedResultsPageView =
                                new SearchedResultsPageView(searchedViewModel, movieId -> {
                                    favoriteController.addFavorite(System.getenv("FLICKSY_USERNAME"), movieId);
                                    return favoriteModel.getState().getMessage();
                                });

                        searchedResultsPageView.setSearchController(searchController);
                        searchedResultsPageView.setMovieDetailController(movieDetailController);
                        searchedResultsPageView.onOpenFavorites(() -> openFavorites.accept("results"));
                        searchedResultsPageView.setAddToWatchlistController(addToWatchlistController);
                        searchedResultsPageView.setUsername(watchlistUser);
                        searchedResultsPageView.onOpenWatchlist(() -> openWatchlist.accept("results"));
                        views.add(searchedResultsPageView, "results");

                        cardLayout.show(views, "results");

                        views.revalidate();
                        views.repaint();
                    });
                }
            });

            // Display the search page initially
            cardLayout.show(views, "search");

            application.setSize(1000, 700);
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}