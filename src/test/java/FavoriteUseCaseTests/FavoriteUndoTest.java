package FavoriteUseCaseTests;

import data_access.FavoriteDataAccessObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.FavoritesPageView;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the saved collection and the gallery's one-step removal history. */
class FavoriteUndoTest {
    @TempDir
    Path directory;

    @Test
    void restorePreservesOrderNewEditsAndOtherAccounts() {
        String file = directory.resolve("favorites.json").toString();
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(file);
        for (int id : List.of(10, 20, 30)) {
            store.addFavorite("Alex", id);
        }
        store.addFavorite("Sam", 20);
        BooleanSupplier undo = store.removeWithUndo("Alex", 20).orElseThrow();
        assertTrue(store.removeWithUndo("Alex", 20).isEmpty());
        store.addFavorite("Alex", 40);
        assertTrue(undo.getAsBoolean());
        assertFalse(undo.getAsBoolean());
        assertEquals(List.of(10, 20, 30, 40), new FavoriteDataAccessObject(file).getFavoriteMovieIds("Alex"));
        assertEquals(List.of(20), store.getFavoriteMovieIds("Sam"));
    }

    @Test
    void independentReAddDoesNotCreateDuplicate() {
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(directory.resolve("f.json").toString());
        store.addFavorite("Alex", 10);
        BooleanSupplier undo = store.removeWithUndo("Alex", 10).orElseThrow();
        store.addFavorite("Alex", 10);
        assertFalse(undo.getAsBoolean());
        assertEquals(List.of(10), store.getFavoriteMovieIds("Alex"));
    }

    @Test
    void buttonsRestoreOnlyLatestRemovalAndForgetItOnAccountChange() throws Exception {
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(directory.resolve("f.json").toString());
        store.addFavorite("Alex", 10);
        store.addFavorite("Alex", 20);
        FavoritesPageView page = onEdt(() -> {
            FavoritesPageView view = new FavoritesPageView(store::getFavoriteMovieIds,
                    id -> new FavoritesPageView.MovieInfo("Movie " + id, ""), store::removeWithUndo);
            view.open("Alex", () -> { });
            return view;
        });
        clickWhenReady(page, "Remove Movie 10 from favorites");
        clickWhenReady(page, "Remove Movie 20 from favorites");
        clickWhenReady(page, "Undo");
        assertEquals(List.of(20), store.getFavoriteMovieIds("Alex"));
        clickWhenReady(page, "Remove Movie 20 from favorites");
        onEdt(() -> {
            page.open("Sam", () -> { });
            assertFalse(findButton(page, "Undo").isEnabled());
            return null;
        });
        assertTrue(store.getFavoriteMovieIds("Sam").isEmpty());
    }

    /** Waits for SwingWorker to publish a card, then clicks its button on the event thread. */
    private static void clickWhenReady(Container page, String name) throws Exception {
        long deadline = System.nanoTime() + 5_000_000_000L;
        do {
            if (onEdt(() -> {
                AbstractButton button = findButton(page, name);
                if (button == null || !button.isEnabled()) {
                    return false;
                }
                button.doClick(0);
                return true;
            })) {
                return;
            }
            Thread.sleep(10);
        } while (System.nanoTime() < deadline);
        fail("Button did not become available: " + name);
    }

    private static AbstractButton findButton(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (child instanceof AbstractButton
                    && name.equals(child.getAccessibleContext().getAccessibleName())) {
                return (AbstractButton) child;
            }
            if (child instanceof Container) {
                AbstractButton found = findButton((Container) child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T> T onEdt(Callable<T> action) throws Exception {
        FutureTask<T> result = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(result);
        return result.get();
    }
}
