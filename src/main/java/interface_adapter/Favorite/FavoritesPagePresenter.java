package interface_adapter.Favorite;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import use_case.Favorite.ViewFavoritesInputBoundary;

/** Keeps the last known display data for each TMDB ID as a fallback for offline lookups. */
public final class FavoritesPagePresenter {
    /** Immutable display data for a single saved movie. */
    public static final class Item {
        /** TMDB ID used for gallery actions. */
        public final int movieId;
        /** Title displayed on the movie card. */
        public final String title;
        /** Poster image URL, or null when unavailable. */
        public final String posterUrl;

        private Item(int movieId, String title, String posterUrl) {
            this.movieId = movieId;
            this.title = title;
            this.posterUrl = posterUrl;
        }
    }

    private final Map<Integer, Item> cache = new ConcurrentHashMap<>();

    /**
     * Keeps search metadata as a fallback until fresh movie details arrive.
     *
     * @param id TMDB movie identifier
     * @param title movie title, or null when unavailable
     * @param posterUrl poster image URL, or null when unavailable
     */
    public void rememberSearchResult(int id, String title, String posterUrl) {
        cache.putIfAbsent(id, new Item(id, title, posterUrl));
    }

    /**
     * Creates an output callback that resolves missing metadata before publishing a gallery item.
     *
     * @param display consumer of gallery items in saved order
     * @return an output boundary for this display consumer
     */
    public ViewFavoritesInputBoundary.Output presentTo(Consumer<Item> display) {
        return (id, title, posterUrl) -> {
            Item item;
            if (title == null) {
                item = cache.get(id);
            } else {
                item = new Item(id, title, posterUrl);
                cache.put(id, item);
            }
            if (item == null || item.title == null || item.title.isBlank()) {
                item = new Item(id, "TMDB movie #" + id, item == null ? null : item.posterUrl);
            }
            display.accept(item);
        };
    }
}
