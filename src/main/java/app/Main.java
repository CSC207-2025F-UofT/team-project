package app;

import javax.swing.JFrame;

/**
 * Entry point for the Movie Diary application.
 */
public class Main {
  /**
   * Builds and displays the main application window.
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    final AppBuilder appBuilder = new AppBuilder();
    final JFrame application = appBuilder
        .addWatchlistView()
        .addWatchlistUseCase()
        // .addSearchView()
        // .addSearchUseCase()
        // .addMovieDetailView()
        // .addMovieDetailUseCase()
        // .addExploreView()
        // .addExploreUseCase()
        .addStatsView()
        .addStatsUseCase()
        .addRecommendationsView()
        .addRecommendationsUseCase()
        .build();

    application.pack();
    application.setLocationRelativeTo(null);
    application.setVisible(true);
  }
}
