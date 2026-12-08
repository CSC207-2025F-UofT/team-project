package use_case;

import java.util.function.Supplier;

import entity.GameState;

/**
 * Saves the current game for whoever is signed in. The use cases call it
 * when a day ends or the game is over, so that progress is never lost
 * and a lost run cannot be loaded back to life.
 */
public class AutoSave {

    /** What the player is told when an autosave did not work. */
    public static final String FAILED_MESSAGE = "Autosave failed. Please save manually.";

    private final SaveGameDataAccessInterface saves;
    private final Supplier<String> username;

    public AutoSave(SaveGameDataAccessInterface saves, Supplier<String> username) {
        this.saves = saves;
        this.username = username;
    }

    public void save(GameState game) throws GamePersistenceException {
        saves.save(username.get(), game);
    }
}
