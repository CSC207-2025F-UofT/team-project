package interface_adapter.Favorite;

import java.util.function.Consumer;
import use_case.Favorite.RemoveFavoriteInputBoundary;
import use_case.Favorite.ViewFavoritesInputBoundary;

public final class FavoritesPageController {
    private final ViewFavoritesInputBoundary load;
    private final RemoveFavoriteInputBoundary remove;
    private final FavoritesPagePresenter presenter;

    public FavoritesPageController(ViewFavoritesInputBoundary load, RemoveFavoriteInputBoundary remove,
                                   FavoritesPagePresenter presenter) {
        this.load = load;
        this.remove = remove;
        this.presenter = presenter;
    }

    public void load(String username, Consumer<FavoritesPagePresenter.Item> display) {
        load.execute(username, presenter.presentTo(display));
    }

    public boolean remove(String username, int movieId) {
        return remove.execute(username, movieId);
    }
}
