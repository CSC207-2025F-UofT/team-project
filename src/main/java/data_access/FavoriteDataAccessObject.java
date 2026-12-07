package data_access;

import org.json.JSONArray;
import org.json.JSONObject;
import use_case.Favorite.FavoriteMovieDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * Stores favourite TMDB movie IDs in a local JSON object keyed by Flicksy
 * username.
 */
public final class FavoriteDataAccessObject
        implements FavoriteMovieDataAccessInterface {
    /** Serializes writes across store instances. */
    private static final Object WRITE_LOCK = new Object();
    /** Path to the saved favorites. */
    private final Path file;

    /**
     * Creates a store backed by the specified JSON file.
     *
     * @param filePath path to the per-user favorites JSON file
     */
    public FavoriteDataAccessObject(final String filePath) {
        file = Path.of(filePath).toAbsolutePath().normalize();
    }

    /** {@inheritDoc} */
    @Override
    public boolean addFavorite(final String username, final int tmdbMovieId) {
        return change(username, tmdbMovieId, ids -> {
            if (ids.contains(tmdbMovieId)) {
                return null;
            }
            ids.add(tmdbMovieId);
            return Boolean.TRUE;
        }).isPresent();
    }

    /**
     * Removes a saved movie from one account.
     *
     * @param username account that owns the favorites
     * @param tmdbMovieId TMDB identifier of the selected movie
     * @return true if an existing entry was removed
     */
    public boolean removeFavorite(
            final String username, final int tmdbMovieId) {
        return removeWithUndo(username, tmdbMovieId).isPresent();
    }

    /**
     * Removes a movie and captures its position under the same file lock.
     * @param username owner of the collection
     * @param tmdbMovieId movie to remove
     * @return a one-use restore action, or empty if the movie was already
     *         absent
     */
    public Optional<BooleanSupplier> removeWithUndo(
            final String username, final int tmdbMovieId) {
        return change(username, tmdbMovieId, ids -> {
            int position = ids.indexOf(tmdbMovieId);
            if (position < 0) {
                return null;
            }
            ids.remove(position);
            return new RemovalMemento(username, tmdbMovieId, position);
        });
    }

    /**
     * Opaque snapshot of the entry before removal. Only its owner can
     * interpret it.
     */
    private final class RemovalMemento implements BooleanSupplier {
        /** Account that owns the movie selection. */
        private final String username;
        /** TMDB ID of the removed movie. */
        private final int movieId;
        /** Index before removal. */
        private final int position;
        /** Whether this restore action has been consumed. */
        private boolean used;

        RemovalMemento(final String account, final int selectedId,
                final int originalIndex) {
            this.username = account;
            this.movieId = selectedId;
            this.position = originalIndex;
        }

        /**
         * Restores the entry once. A write failure leaves the snapshot
         * available for retry.
         */
        @Override
        public synchronized boolean getAsBoolean() {
            if (used) {
                return false;
            }
            boolean restored = change(username, movieId, ids -> {
                if (ids.contains(movieId)) {
                    return null;
                }
                ids.add(Math.min(position, ids.size()), movieId);
                return Boolean.TRUE;
            }).isPresent();
            used = true;
            return restored;
        }
    }

    /**
     * Commits a change while holding the file lock. A null result means no
     * change.
     * @return result if a change was committed
     * @param <T> type of the change result
     * @param username owner of the favorites
     * @param tmdbMovieId selected TMDB ID
     * @param edit operation on the saved IDs
     */
    private <T> Optional<T> change(final String username, final int tmdbMovieId,
            final Function<List<Integer>, T> edit) {
        if (username == null || username.isBlank() || tmdbMovieId <= 0) {
            throw new IllegalArgumentException(
                    "A username and a positive movie ID are required.");
        }

        synchronized (WRITE_LOCK) {
            try {
                Files.createDirectories(file.getParent());
                Path lockFile =
                        file.resolveSibling(file.getFileName() + ".lock");
                try (FileChannel channel = FileChannel.open(lockFile,
                             StandardOpenOption.CREATE,
                             StandardOpenOption.WRITE);
                        FileLock lock = channel.lock()) {
                    JSONObject favorites = load();
                    List<Integer> ids = movieIds(favorites, username);
                    T result = edit.apply(ids);
                    if (result == null) {
                        return Optional.empty();
                    }
                    favorites.put(username, new JSONArray(ids));
                    save(favorites);
                    return Optional.of(result);
                }
            } catch (IOException exception) {
                throw new UncheckedIOException(
                        "Could not save favourites to " + file, exception);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean isFavorite(final String username, final int tmdbMovieId) {
        return getFavoriteMovieIds(username).contains(tmdbMovieId);
    }

    /** {@inheritDoc} */
    @Override
    public List<Integer> getFavoriteMovieIds(final String username) {
        try {
            return movieIds(load(), username);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Could not read favourites from " + file, exception);
        }
    }

    /**
     * Reads the JSON store, treating a missing or empty file as an empty
     * store.
     * @return saved accounts and their movie IDs
     */
    private JSONObject load() throws IOException {
        try {
            String content = Files.readString(file);
            return content.isBlank() ? new JSONObject()
                                     : new JSONObject(content);
        } catch (NoSuchFileException missing) {
            return new JSONObject();
        }
    }

    /**
     * Reads one account’s IDs in their saved order.
     * @return saved IDs in display order
     * @param favorites per-account favorites data
     * @param username owner of the favorites
     */
    private static List<Integer> movieIds(
            final JSONObject favorites, final String username) {
        List<Integer> ids = new ArrayList<>();
        if (favorites.has(username)) {
            JSONArray movies = favorites.getJSONArray(username);
            for (int i = 0; i < movies.length(); i++) {
                ids.add(movies.getInt(i));
            }
        }
        return ids;
    }

    /**
     * Replaces the JSON store atomically using a temporary file in the same
     * directory.
     * @param favorites per-account favorites data
     */
    private void save(final JSONObject favorites) throws IOException {
        Path temp =
                Files.createTempFile(file.getParent(), "favorites-", ".tmp");
        try {
            Files.writeString(temp, favorites.toString(2));
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
