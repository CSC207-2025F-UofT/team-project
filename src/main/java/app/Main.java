
package app;

import javax.swing.*;

/**
 * Starts the Flicksy application with its configured use cases
 */

public class AppPreview {
public class Main {

    /**
     * Starts the application on the event dispatch thread and registers the favorites gallery
     * with the same login session and search results as the other use cases.
     * @param args command-line arguments
     */

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppBuilder builder = new AppBuilder();

            builder.addSignupUseCase();
            builder.addLoginView();
            builder.addLoginUseCase();
            builder.addLogoutUseCase();
            builder.addCommentsAndRatingsUseCase();
            builder.addSearchUseCase();
            builder.addMovieDetailUseCase();
            builder.addWatchlistUseCases();
            builder.addFavoriteUseCase();

            JFrame application = builder.build();
            application.setVisible(true);
        });
    }
}
