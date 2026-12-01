package interface_adapter.Favorite;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import use_case.Favorite.ViewFavoritesInputBoundary;

/** Keeps the last known display data for each TMDB ID as a fallback for offline lookups. */
public final class FavoritesPagePresenter {
    public static final class Item {
        public final int movieId;
        public final String title;
        public final String posterUrl;

        private Item(int movieId, String title, String posterUrl) {
            this.movieId = movieId;
            this.title = title;
            this.posterUrl = posterUrl;
        }
    }

    private final Map<Integer, Item> cache = new ConcurrentHashMap<>();

    public void rememberSearchResult(int id, String title, String posterUrl) {
        cache.putIfAbsent(id, new Item(id, title, posterUrl));
    }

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
