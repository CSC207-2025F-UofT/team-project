
package app;

import data_access.spotify.PlaylistBackedLikedSongsDAO;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Main entry point for Music Explorer.DA
 */
public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            final AppBuilder appBuilder = new AppBuilder();

            final JFrame application = appBuilder
                    .addLoginView()
                    .addSignupView()
                    .addLoggedInView()
                    .addSongCollectionView()
                    .addGeneratePlaylistView()

                    .addSignupUseCase()
                    .addLoginUseCase()
                    .addLogoutUseCase()

                    .addSpotifyUseCases()
                    .addSpotifyLibraryUseCases()

                    .addSearchTracksUseCase()

                    .addGeneratePlaylistUseCase(
                            new PlaylistBackedLikedSongsDAO(
                                    appBuilder.getPlaylistDataAccessObject()))

                    .build();
        AppBuilder appBuilder = new AppBuilder();
        final LikedSongsDataAccessInterface likedSongsDao = createTempLikedSongsDao();
        final JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addSongCollectionView()
                .addLibraryView()
                .addGeneratePlaylistView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addSpotifyUseCases()
                .addSearchTracksUseCase()
                .addLibraryUseCase(likedSongsDao)
                .addGeneratePlaylistUseCase(likedSongsDao)
                .build();

            application.pack();

            application.setLocationRelativeTo(null);

            application.setVisible(true);
        });
    }
}
