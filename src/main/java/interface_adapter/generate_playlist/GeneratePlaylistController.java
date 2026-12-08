package interface_adapter.generate_playlist;

import entity.Song;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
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
    private final ExecutorService executor;

    /**
     * Constructs a controller that uses the user's stored liked songs.
     *
     * @param interactor the use case input boundary
     */
    public GeneratePlaylistController(GeneratePlaylistInputBoundary interactor) {
        this(interactor, null);
    }

    /**
     * Constructs a controller backed by a single-threaded daemon executor and an
     * optional supplier of seed songs (such as the active SongCollectionViewModel).
     *
     * @param interactor        the use case input boundary
     * @param seedSongsSupplier supplies seed songs from the currently displayed collection
     */
    public GeneratePlaylistController(GeneratePlaylistInputBoundary interactor,
                                      Supplier<List<Song>> seedSongsSupplier) {
        this.interactor = interactor;
        this.seedSongsSupplier = seedSongsSupplier;
        this.executor = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable runnable) {
                final Thread thread = new Thread(runnable, "generate-playlist-worker");
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    /**
     * Triggers personalized playlist generation using the active song collection
     * (falling back to liked songs if the collection is empty).
     *
     * @param playlistName desired name for the playlist (blank uses default)
     * @param genreFilter  optional genre filter
     * @param artistFilter optional artist filter
     * @param playlistSize target number of tracks
     */
    public void execute(final String playlistName,
                        final String genreFilter,
                        final String artistFilter,
                        final int playlistSize) {
        final List<Song> seeds = seedSongsSupplier == null
                ? Collections.<Song>emptyList()
                : seedSongsSupplier.get();
        execute(playlistName, genreFilter, artistFilter, playlistSize, seeds);
    }

    /**
     * Triggers personalized playlist generation with an explicit seed song list.
     *
     * @param playlistName desired name for the playlist (blank uses default)
     * @param genreFilter  optional genre filter
     * @param artistFilter optional artist filter
     * @param playlistSize target number of tracks
     * @param seedSongs    optional seed songs (null or empty falls back to liked songs)
     */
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