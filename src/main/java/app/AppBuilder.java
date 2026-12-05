package app;

import data_access.JsonMovieDataAccessObject;
import data_access.TmdbRecommendationsDataAccessObject;
import entity.Movie;
import entity.Review;
import interface_adapter.ViewManagerModel;
import interface_adapter.recommendations.RecommendationsController;
import interface_adapter.recommendations.RecommendationsPresenter;
import interface_adapter.recommendations.RecommendationsViewModel;
import interface_adapter.stats.StatsController;
import interface_adapter.stats.StatsPresenter;
import interface_adapter.stats.StatsViewModel;
import interface_adapter.watchlist.WatchlistController;
import interface_adapter.watchlist.WatchlistPresenter;
import interface_adapter.watchlist.WatchlistViewModel;
import java.awt.CardLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.recommendations.RecommendationsInteractor;
import use_case.stats.StatsInputBoundary;
import use_case.stats.StatsInteractor;
import use_case.stats.StatsOutputBoundary;
import use_case.watchlist.WatchlistInputBoundary;
import use_case.watchlist.WatchlistInteractor;
import use_case.watchlist.WatchlistOutputBoundary;
import view.RecommendationsView;
import view.StatsView;
import view.ViewManager;
import view.WatchlistView;

/**
 * Assembles the views, controllers, presenters, interactors, and data access objects
 * for the Movie Diary application.
 */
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

  /**
   * Creates a new application builder and configures the root card layout.
   */
  public AppBuilder() {
    cardPanel.setLayout(cardLayout);
  }

  private static JsonMovieDataAccessObject initDataAccessObject() {
    final File file = new File("data/movies.json");
    final boolean isNewFile = !file.exists() || file.length() == 0;
    final JsonMovieDataAccessObject dao = new JsonMovieDataAccessObject("data/movies.json");
    if (isNewFile) {
      // Seed sample movies with valid TMDB IDs:
      // 27205 (Inception), 496243 (Parasite), 346648 (Paddington 2)
      dao.saveReview(new Review(
          new Movie(27205, "Inception", 2010, Set.of("Sci-Fi", "Action"), "Christopher Nolan",
              "A thief who steals corporate secrets through dream-sharing technology.", "", 148),
          4.5, "Mind-bending thriller with incredible visuals and score.",
          LocalDate.of(2026, 10, 3)
      ));
      dao.saveReview(new Review(
          new Movie(496243, "Parasite", 2019, Set.of("Thriller", "Drama"), "Bong Joon-ho",
              "Greed and class discrimination threaten the relationship between wealthy and "
                  + "destitute families.", "", 132),
          5.0, "Masterpiece in storytelling and social commentary.",
          LocalDate.of(2026, 10, 20)
      ));
      dao.saveReview(new Review(
          new Movie(346648, "Paddington 2", 2017, Set.of("Family", "Comedy"), "Paul King",
              "Paddington picks up odd jobs to buy a pop-up book, which gets stolen.", "", 103),
          4.0, "Pure joy from start to finish.", LocalDate.of(2026, 11, 2)
      ));
    }
    return dao;
  }

  /**
   * Adds the watchlist view to the application.
   *
   * @return this builder
   */
  public AppBuilder addWatchlistView() {
    watchlistViewModel = new WatchlistViewModel();
    watchlistView = new WatchlistView(watchlistViewModel);
    cardPanel.add(watchlistView, WatchlistViewModel.VIEW_NAME);
    addGoToMenuItem("Watchlist", WatchlistViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the watchlist use case and loads initial watchlist entries.
   *
   * @return this builder
   */
  public AppBuilder addWatchlistUseCase() {
    final WatchlistOutputBoundary watchlistOutputBoundary =
        new WatchlistPresenter(viewManagerModel, watchlistViewModel);
    final WatchlistInputBoundary watchlistInteractor =
        new WatchlistInteractor(movieDataAccessObject, watchlistOutputBoundary);
    watchlistController = new WatchlistController(watchlistInteractor);
    watchlistView.setWatchlistController(watchlistController);
    watchlistController.loadWatchlist();
    return this;
  }

  /**
   * Adds the search view to the application.
   *
   * @return this builder
   */
  public AppBuilder addSearchView() {
    // searchViewModel = new SearchViewModel();
    // searchView = new SearchView(searchViewModel);
    // cardPanel.add(searchView, SearchViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the search use case.
   *
   * @return this builder
   */
  public AppBuilder addSearchUseCase() {
    // final SearchOutputBoundary searchOutputBoundary =
    //     new SearchPresenter(viewManagerModel, searchViewModel);
    // final SearchInputBoundary searchInteractor =
    //     new SearchInteractor(dataAccessObject, searchOutputBoundary);
    // final SearchController searchController = new SearchController(searchInteractor);
    // searchView.setSearchController(searchController);
    return this;
  }

  /**
   * Adds the movie detail view to the application.
   *
   * @return this builder
   */
  public AppBuilder addMovieDetailView() {
    // movieDetailViewModel = new MovieDetailViewModel();
    // movieDetailView = new MovieDetailView(movieDetailViewModel);
    // cardPanel.add(movieDetailView, MovieDetailViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the movie detail use case.
   *
   * @return this builder
   */
  public AppBuilder addMovieDetailUseCase() {
    // final MovieDetailOutputBoundary movieDetailOutputBoundary =
    //     new MovieDetailPresenter(viewManagerModel, movieDetailViewModel);
    // final MovieDetailInputBoundary movieDetailInteractor =
    //     new MovieDetailInteractor(dataAccessObject, movieDetailOutputBoundary);
    // final MovieDetailController movieDetailController =
    //     new MovieDetailController(movieDetailInteractor);
    // movieDetailView.setMovieDetailController(movieDetailController);
    return this;
  }

  /**
   * Adds the explore view to the application.
   *
   * @return this builder
   */
  public AppBuilder addExploreView() {
    // exploreViewModel = new ExploreViewModel();
    // exploreView = new ExploreView(exploreViewModel);
    // cardPanel.add(exploreView, ExploreViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the explore use case.
   *
   * @return this builder
   */
  public AppBuilder addExploreUseCase() {
    // final ExploreOutputBoundary exploreOutputBoundary =
    //     new ExplorePresenter(viewManagerModel, exploreViewModel);
    // final ExploreInputBoundary exploreInteractor =
    //     new ExploreInteractor(dataAccessObject, exploreOutputBoundary);
    // final ExploreController exploreController = new ExploreController(exploreInteractor);
    // exploreView.setExploreController(exploreController);
    return this;
  }

  /**
   * Adds the stats view to the application.
   *
   * @return this builder
   */
  public AppBuilder addStatsView() {
    statsViewModel = new StatsViewModel();
    statsView = new StatsView(statsViewModel);
    cardPanel.add(statsView, StatsViewModel.VIEW_NAME);
    addGoToMenuItem("Stats", StatsViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the stats use case.
   *
   * @return this builder
   */
  public AppBuilder addStatsUseCase() {
    final StatsOutputBoundary statsOutputBoundary =
        new StatsPresenter(viewManagerModel, statsViewModel);
    final StatsInputBoundary statsInteractor =
        new StatsInteractor(movieDataAccessObject, statsOutputBoundary);
    final StatsController statsController = new StatsController(statsInteractor);
    statsView.setStatsController(statsController);
    return this;
  }

  /**
   * Adds the recommendations view to the application.
   *
   * @return this builder
   */
  public AppBuilder addRecommendationsView() {
    recommendationsViewModel = new RecommendationsViewModel();
    recommendationsView = new RecommendationsView(recommendationsViewModel);
    cardPanel.add(recommendationsView, RecommendationsViewModel.VIEW_NAME);
    addGoToMenuItem("Recommendations", RecommendationsViewModel.VIEW_NAME);
    return this;
  }

  /**
   * Wires the recommendations use case.
   *
   * @return this builder
   */
  public AppBuilder addRecommendationsUseCase() {
    final RecommendationsInteractor recommendationsInteractor = new RecommendationsInteractor(
        movieDataAccessObject,
        new TmdbRecommendationsDataAccessObject(),
        new RecommendationsPresenter(recommendationsViewModel));
    recommendationsView.setRecommendationsController(
        new RecommendationsController(recommendationsInteractor));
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

  /**
   * Builds and returns the configured main application frame.
   *
   * @return the main {@link JFrame}
   */
  public JFrame build() {
    final JFrame application = new JFrame("Movie Diary");
    application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

    final JMenuBar menuBar = new JMenuBar();
    menuBar.add(goToMenu);
    application.setJMenuBar(menuBar);

    application.add(cardPanel);

    viewManagerModel.setState(WatchlistViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();

    return application;
  }
}
