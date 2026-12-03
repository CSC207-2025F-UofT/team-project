package interface_adapter.Favorite;

import java.util.function.Consumer;
import use_case.Favorite.RemoveFavoriteInputBoundary;
import use_case.Favorite.ViewFavoritesInputBoundary;

/** Routes gallery load and removal requests to their use-case boundaries. */
public final class FavoritesPageController {
    private final ViewFavoritesInputBoundary load;
    private final RemoveFavoriteInputBoundary remove;
    private final FavoritesPagePresenter presenter;

    /**
     * Connects the gallery to the view and remove use cases.
     *
     * @param load input boundary for viewing favorites
     * @param remove input boundary for removing a favorite
     * @param presenter adapter that receives use-case results
     */
    public FavoritesPageController(ViewFavoritesInputBoundary load, RemoveFavoriteInputBoundary remove,
                                   FavoritesPagePresenter presenter) {
        this.load = load;
        this.remove = remove;
        this.presenter = presenter;
    }

    /**
     * Loads the account’s gallery and delivers each item to the display consumer.
     *
     * @param username account that owns the favorites
     * @param display consumer of gallery items in saved order
     */
    public void load(String username, Consumer<FavoritesPagePresenter.Item> display) {
        load.execute(username, presenter.presentTo(display));
    }

    /**
     * Requests removal of this movie from the specified account.
     *
     * @param username account that owns the favorites
     * @param movieId TMDB identifier of the selected movie
     * @return true if an existing entry was removed
     */
    public boolean remove(String username, int movieId) {
        return remove.execute(username, movieId);
    }
}
