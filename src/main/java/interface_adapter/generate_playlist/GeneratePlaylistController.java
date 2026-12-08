package interface_adapter.generate_playlist;

import entity.Song;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Function;
import java.util.function.Supplier;
import use_case.generate_playlist.GeneratePlaylistInputBoundary;
import use_case.generate_playlist.GeneratePlaylistInputData;

/**
 * Controller for the Generate Personalized Playlist use case.
 * Executes playlist generation sequentially off the Swing EDT so API calls
 * never block the UI.
 */
public class GeneratePlaylistController {

    private final GeneratePlaylistInputBoundary interactor;
    private final Supplier<List<Song>> seedSongsSupplier;
    private final Function<String, List<Song>> seedSourceResolver;
    private final ExecutorService executor;

    public GeneratePlaylistController(GeneratePlaylistInputBoundary interactor) {
        this(interactor, null, null);
    }

    public GeneratePlaylistController(GeneratePlaylistInputBoundary interactor,
                                      Supplier<List<Song>> seedSongsSupplier) {
        this(interactor, seedSongsSupplier, null);
    }

    public GeneratePlaylistController(GeneratePlaylistInputBoundary interactor,
                                      Supplier<List<Song>> seedSongsSupplier,
                                      Function<String, List<Song>> seedSourceResolver) {
        this.interactor = interactor;
        this.seedSongsSupplier = seedSongsSupplier;
        this.seedSourceResolver = seedSourceResolver;
        this.executor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable runnable) {
                final Thread thread = new Thread(runnable, "generate-playlist-worker");
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    public void execute(final String playlistName,
                        final String genreFilter,
                        final String artistFilter,
                        final int playlistSize) {
        final List<Song> seeds = seedSongsSupplier == null
                ? Collections.<Song>emptyList()
                : seedSongsSupplier.get();
        execute(playlistName, genreFilter, artistFilter, playlistSize, seeds);
    }

    public void execute(final String playlistName,
                        final String genreFilter,
                        final String artistFilter,
                        final int playlistSize,
                        final String sourceId) {
        final List<Song> seeds;
        if (seedSourceResolver != null && sourceId != null && !sourceId.isEmpty()) {
            seeds = seedSourceResolver.apply(sourceId);
        } else if (seedSongsSupplier != null) {
            seeds = seedSongsSupplier.get();
        } else {
            seeds = Collections.emptyList();
        }
        execute(playlistName, genreFilter, artistFilter, playlistSize, seeds);
    }

    public void execute(final String playlistName,
                        final String genreFilter,
                        final String artistFilter,
                        final int playlistSize,
                        final List<Song> seedSongs) {
        final GeneratePlaylistInputData inputData = new GeneratePlaylistInputData(
                playlistName, genreFilter, artistFilter, playlistSize, seedSongs);
        executor.submit(new Runnable() {
            @Override
            public void run() {
                interactor.execute(inputData);
            }
        });
    }
}