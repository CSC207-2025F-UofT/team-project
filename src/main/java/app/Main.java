package app;

import entity.Song;
import use_case.generate_playlist.LikedSongsDataAccessInterface;

import javax.swing.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        final LikedSongsDataAccessInterface likedSongsDao = createTempLikedSongsDao();
        final JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addSongCollectionView()
                .addLibraryView()
                .addGeneratePlaylistView()
                .addAnalyzeTracksView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addSpotifyUseCases()
                .addSearchTracksUseCase()
                .addLibraryUseCase(likedSongsDao)
                .addGeneratePlaylistUseCase(likedSongsDao)
                .addAnalyzeTracksUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }

    private static LikedSongsDataAccessInterface createTempLikedSongsDao() {
        final List<Song> sampleSongs = Arrays.asList(
                new Song(
                        "0VjIjW4GlUZAMYd2vXMi3b",
                        "Blinding Lights",
                        Collections.singletonList("The Weeknd"),
                        Collections.singletonList("1Xyo4u8uXC1ZmMpatF05PJ"),
                        "After Hours",
                        Arrays.asList("synthpop", "pop"),
                        2020,
                        ""),
                new Song(
                        "6K4t31amVTZDgR3sKmwU3W",
                        "The Less I Know The Better",
                        Collections.singletonList("Tame Impala"),
                        Collections.singletonList("5INjqkS1o8h1imAzPqGZBb"),
                        "Currents",
                        Arrays.asList("psychedelic pop", "indie rock"),
                        2015,
                        ""),
                new Song(
                        "3FtYbEfBqAlGO46NUDQSAt",
                        "Electric Feel",
                        Collections.singletonList("MGMT"),
                        Collections.singletonList("0SwO7SWeDHJijQ3XNS7xEE"),
                        "Oracular Spectacular",
                        Arrays.asList("indie pop", "synthpop"),
                        2007,
                        ""),
                new Song(
                        "2Foc5Q5nqNiosCNqttzHof",
                        "Get Lucky",
                        Collections.singletonList("Daft Punk"),
                        Collections.singletonList("4tZwfgrHOc3mvqYlEYSvVi"),
                        "Random Access Memories",
                        Arrays.asList("electronic", "disco"),
                        2013,
                        "")
        );
        return new LikedSongsDataAccessInterface() {
            @Override
            public List<Song> getLikedSongs(String userId) {
                return sampleSongs;
            }
        };
    }
}
