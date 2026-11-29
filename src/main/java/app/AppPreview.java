
package app;

import javax.swing.*;

/**
 * Starts the Flicksy application with its configured use cases
 */

public class AppPreview {

    /**
     * Starts the application on the event dispatch thread
     * @param args command-line arguments
     */

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppBuilder builder = new AppBuilder();

            builder.addSignupUseCase();
            builder.addLoginView();
            builder.addLoginUseCase();
            builder.addLogoutUseCase();
            builder.addReviewsUseCase();
            builder.addSearchUseCase();
            builder.addMovieDetailUseCase();
            builder.addWatchlistUseCases();
            builder.addFavoriteUseCase();

            JFrame application = builder.build();
            application.setVisible(true);
        });
    }
}
