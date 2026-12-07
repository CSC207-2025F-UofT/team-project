package favorite;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/** Tests persistence and undo after removing a favorite. */
class FavoriteUndoTest {
    /** Identifier of the first movie. */
    private static final int FIRST_ID = 10;
    /** Identifier of the second movie. */
    private static final int SECOND_ID = 20;
    /** Identifier of the third movie. */
    private static final int THIRD_ID = 30;
    /** Identifier of the newly added movie. */
    private static final int NEW_ID = 40;
    /** Maximum wait for gallery updates, in nanoseconds. */
    private static final long TIMEOUT_NANOS = 5_000_000_000L;
    /** Delay between button checks, in milliseconds. */
    private static final long POLL_MILLIS = 10;

    @Test
    void restorePreservesOrderNewEditsAndOtherAccounts(
            @TempDir final Path directory) {
        String file = directory.resolve("favorites.json").toString();
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(file);
        for (int id : List.of(FIRST_ID, SECOND_ID, THIRD_ID)) {
            store.addFavorite("Alex", id);
        }
        store.addFavorite("Sam", SECOND_ID);
        BooleanSupplier undo = store.removeWithUndo("Alex",
                SECOND_ID).orElseThrow();
        assertTrue(store.removeWithUndo("Alex", SECOND_ID).isEmpty());
        store.addFavorite("Alex", NEW_ID);
        assertTrue(undo.getAsBoolean());
        assertFalse(undo.getAsBoolean());
        assertEquals(List.of(FIRST_ID, SECOND_ID, THIRD_ID, NEW_ID),
                new FavoriteDataAccessObject(file).getFavoriteMovieIds("Alex"));
        assertEquals(List.of(SECOND_ID), store.getFavoriteMovieIds("Sam"));
    }

    @Test
    void independentReAddDoesNotCreateDuplicate(
            @TempDir final Path directory) {
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(
                directory.resolve("f.json").toString());
        store.addFavorite("Alex", FIRST_ID);
        BooleanSupplier undo = store.removeWithUndo("Alex",
                FIRST_ID).orElseThrow();
        store.addFavorite("Alex", FIRST_ID);
        assertFalse(undo.getAsBoolean());
        assertEquals(List.of(FIRST_ID), store.getFavoriteMovieIds("Alex"));
    }

    @Test
    void buttonsRestoreOnlyLatestRemovalAndForgetItOnAccountChange(
            @TempDir final Path directory) throws Exception {
        FavoriteDataAccessObject store = new FavoriteDataAccessObject(
                directory.resolve("f.json").toString());
        store.addFavorite("Alex", FIRST_ID);
        store.addFavorite("Alex", SECOND_ID);
        FavoritesPageView page = onEdt(() -> {
            FavoritesPageView view = new FavoritesPageView(
                    store::getFavoriteMovieIds,
                    id -> new FavoritesPageView.MovieInfo("Movie " + id, ""),
                    store::removeWithUndo);
            view.open("Alex", () -> { });
            return view;
        });
        clickWhenReady(page, "Remove Movie " + FIRST_ID + " from favorites");
        clickWhenReady(page, "Remove Movie " + SECOND_ID + " from favorites");
        clickWhenReady(page, "Undo");
        assertEquals(List.of(SECOND_ID), store.getFavoriteMovieIds("Alex"));
        clickWhenReady(page, "Remove Movie " + SECOND_ID + " from favorites");
        onEdt(() -> {
            page.open("Sam", () -> { });
            assertFalse(findButton(page, "Undo").isEnabled());
            return null;
        });
        assertTrue(store.getFavoriteMovieIds("Sam").isEmpty());
    }

    /**
     * Waits for a gallery button and clicks it on the event thread.
     *
     * @param page gallery to search
     * @param name accessible button name
     * @throws Exception if the event thread or polling is interrupted
     */
    private static void clickWhenReady(final Container page,
            final String name) throws Exception {
        long deadline = System.nanoTime() + TIMEOUT_NANOS;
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
            Thread.sleep(POLL_MILLIS);
        } while (System.nanoTime() < deadline);
        fail("Button did not become available: " + name);
    }

    private static AbstractButton findButton(final Container parent,
            final String name) {
        for (Component child : parent.getComponents()) {
            if (child instanceof AbstractButton
                    && name.equals(child.getAccessibleContext()
                            .getAccessibleName())) {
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

    private static <T> T onEdt(final Callable<T> action) throws Exception {
        FutureTask<T> result = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(result);
        return result.get();
    }
}
