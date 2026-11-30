package app;

import data_access.JsonMovieDataAccessObject;
import data_access.TmdbRecommendationsDataAccessObject;
import entity.Movie;
import entity.Review;
import interface_adapter.ViewManagerModel;
import interface_adapter.movie_detail.MovieDetailState;
import interface_adapter.movie_detail.MovieDetailViewModel;
import interface_adapter.recommendations.RecommendationsController;
import interface_adapter.recommendations.RecommendationsPresenter;
import interface_adapter.recommendations.RecommendationsViewModel;
import interface_adapter.stats.StatsController;
import interface_adapter.stats.StatsPresenter;
import interface_adapter.stats.StatsViewModel;
import interface_adapter.watchlist.WatchlistController;
import interface_adapter.watchlist.WatchlistPresenter;
import interface_adapter.watchlist.WatchlistViewModel;
import use_case.recommendations.RecommendationsInteractor;
import use_case.stats.StatsInputBoundary;
import use_case.stats.StatsInteractor;
import use_case.stats.StatsOutputBoundary;
import use_case.watchlist.WatchlistInputBoundary;
import use_case.watchlist.WatchlistInteractor;
import use_case.watchlist.WatchlistOutputBoundary;
import view.RecommendationsView;
import view.StatsView;
import view.MovieDetailView;
import view.ViewManager;
import view.WatchlistView;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.Set;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    private WatchlistView watchlistView;
    private WatchlistViewModel watchlistViewModel;
    private WatchlistController watchlistController;

    private final JsonMovieDataAccessObject movieDataAccessObject = initDataAccessObject();

    // private SearchViewModel searchViewModel;
    // private SearchView searchView;

    // private MovieDetailViewModel movieDetailViewModel;
    // private MovieDetailView movieDetailView;

    // private ExploreViewModel exploreViewModel;
    // private ExploreView exploreView;

    private StatsViewModel statsViewModel;
    private StatsView statsView;

    private RecommendationsViewModel recommendationsViewModel;
    private RecommendationsView recommendationsView;

    private final JMenu goToMenu = new JMenu("Go to");

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    private static JsonMovieDataAccessObject initDataAccessObject() {
        final File file = new File("data/movies.json");
        final boolean isNewFile = !file.exists() || file.length() == 0;
        final JsonMovieDataAccessObject dao = new JsonMovieDataAccessObject("data/movies.json");
        if (isNewFile) {
            // Seed sample movies with valid TMDB IDs: 27205 (Inception), 496243 (Parasite), 346648 (Paddington 2)
            dao.saveReview(new Review(
                    new Movie(27205, "Inception", 2010, Set.of("Sci-Fi", "Action"), "Christopher Nolan",
                            "A thief who steals corporate secrets through dream-sharing technology.", "", 148),
                    4.5, "Mind-bending thriller with incredible visuals and score.", LocalDate.of(2026, 10, 3)
            ));
            dao.saveReview(new Review(
                    new Movie(496243, "Parasite", 2019, Set.of("Thriller", "Drama"), "Bong Joon-ho",
                            "Greed and class discrimination threaten the relationship between wealthy and destitute families.", "", 132),
                    5.0, "Masterpiece in storytelling and social commentary.", LocalDate.of(2026, 10, 20)
            ));
            dao.saveReview(new Review(
                    new Movie(346648, "Paddington 2", 2017, Set.of("Family", "Comedy"), "Paul King",
                            "Paddington picks up odd jobs to buy a pop-up book, which gets stolen.", "", 103),
                    4.0, "Pure joy from start to finish.", LocalDate.of(2026, 11, 2)
            ));
        }
        return dao;
    }

    public AppBuilder addWatchlistView() {
        watchlistViewModel = new WatchlistViewModel();
        watchlistView = new WatchlistView(watchlistViewModel);
        cardPanel.add(watchlistView, WatchlistViewModel.VIEW_NAME);
        addGoToMenuItem("Watchlist", WatchlistViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addWatchlistUseCase() {
        final WatchlistOutputBoundary watchlistOutputBoundary = new WatchlistPresenter(viewManagerModel, watchlistViewModel);
        final WatchlistInputBoundary watchlistInteractor = new WatchlistInteractor(movieDataAccessObject, watchlistOutputBoundary);
        watchlistController = new WatchlistController(watchlistInteractor);
        watchlistView.setWatchlistController(watchlistController);
        watchlistController.loadWatchlist();
        return this;
    }

    public AppBuilder addSearchView() {
        // searchViewModel = new SearchViewModel();
        // searchView = new SearchView(searchViewModel);
        // cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSearchUseCase() {
        // final SearchOutputBoundary searchOutputBoundary = new SearchPresenter(viewManagerModel, searchViewModel);
        // final SearchInputBoundary searchInteractor = new SearchInteractor(dataAccessObject, searchOutputBoundary);
        // final SearchController searchController = new SearchController(searchInteractor);
        // searchView.setSearchController(searchController);
        return this;
    }

    public AppBuilder addMovieDetailView() {
        return addMovieDetailView(new MovieDetailState());
    }

    public AppBuilder addMovieDetailView(MovieDetailState state) {
        MovieDetailViewModel viewModel = new MovieDetailViewModel();
        viewModel.setState(state);
        MovieDetailView view = new MovieDetailView(viewModel);
        cardPanel.add(view, MovieDetailViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addMovieDetailUseCase() {
        // final MovieDetailOutputBoundary movieDetailOutputBoundary = new MovieDetailPresenter(viewManagerModel, movieDetailViewModel);
        // final MovieDetailInputBoundary movieDetailInteractor = new MovieDetailInteractor(dataAccessObject, movieDetailOutputBoundary);
        // final MovieDetailController movieDetailController = new MovieDetailController(movieDetailInteractor);
        // movieDetailView.setMovieDetailController(movieDetailController);
        return this;
    }

    public AppBuilder addExploreView() {
        // exploreViewModel = new ExploreViewModel();
        // exploreView = new ExploreView(exploreViewModel);
        // cardPanel.add(exploreView, ExploreViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addExploreUseCase() {
        // final ExploreOutputBoundary exploreOutputBoundary = new ExplorePresenter(viewManagerModel, exploreViewModel);
        // final ExploreInputBoundary exploreInteractor = new ExploreInteractor(dataAccessObject, exploreOutputBoundary);
        // final ExploreController exploreController = new ExploreController(exploreInteractor);
        // exploreView.setExploreController(exploreController);
        return this;
    }

    public AppBuilder addStatsView() {
        statsViewModel = new StatsViewModel();
        statsView = new StatsView(statsViewModel);
        cardPanel.add(statsView, StatsViewModel.VIEW_NAME);
        addGoToMenuItem("Stats", StatsViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addStatsUseCase() {
        final StatsOutputBoundary statsOutputBoundary = new StatsPresenter(viewManagerModel, statsViewModel);
        final StatsInputBoundary statsInteractor = new StatsInteractor(movieDataAccessObject, statsOutputBoundary);
        final StatsController statsController = new StatsController(statsInteractor);
        statsView.setStatsController(statsController);
        return this;
    }

    public AppBuilder addRecommendationsView() {
        recommendationsViewModel = new RecommendationsViewModel();
        recommendationsView = new RecommendationsView(recommendationsViewModel);
        cardPanel.add(recommendationsView, RecommendationsViewModel.VIEW_NAME);
        addGoToMenuItem("Recommendations", RecommendationsViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addRecommendationsUseCase() {
        final RecommendationsInteractor recommendationsInteractor = new RecommendationsInteractor(
                movieDataAccessObject,
                new TmdbRecommendationsDataAccessObject(),
                new RecommendationsPresenter(recommendationsViewModel));
        recommendationsView.setRecommendationsController(new RecommendationsController(recommendationsInteractor));
        return this;
    }

    private void addGoToMenuItem(String label, String viewName) {
        final JMenuItem item = new JMenuItem(label);
        item.addActionListener(event -> {
            viewManagerModel.setState(viewName);
            viewManagerModel.notifyViewChanged();
        });
        goToMenu.add(item);
    }

    public JFrame build() {
        return build(WatchlistViewModel.VIEW_NAME);
    }

    public JFrame build(String initialView) {
        final JFrame application = new JFrame("Movie Diary");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        final JMenuBar menuBar = new JMenuBar();
        menuBar.add(goToMenu);
        application.setJMenuBar(menuBar);

        application.add(cardPanel);

        viewManagerModel.setState(initialView);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
