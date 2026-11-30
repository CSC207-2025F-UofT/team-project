package use_case;

import entity.state.GameSnapshot;
import java.util.Optional;

/** Access to the game's single manual save slot. */
public interface GameSaveDataAccessInterface {
    /** Replaces the previous save or throws DataAccessException on failure. */
    void save(GameSnapshot snapshot);

    /** Returns empty for a missing slot and throws DataAccessException for an unreadable save. */
    Optional<GameSnapshot> load();
}
