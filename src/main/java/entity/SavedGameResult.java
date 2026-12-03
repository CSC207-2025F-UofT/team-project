package entity;

import java.util.List;
import java.util.Objects;

public record SavedGameResult(GameResult result, List<TileSnapshot> tiles) {

    public SavedGameResult {
        Objects.requireNonNull(result, "Game result is required.");
        tiles = tiles == null ? List.of() : List.copyOf(tiles);
    }

    public record TileSnapshot(int x, int y,
                               String characterName,
                               String characterOwnerName,
                               Integer characterHp,
                               String sorceryName,
                               List<String> spellNames) {
        public TileSnapshot {
            spellNames = spellNames == null ? List.of() : List.copyOf(spellNames);
        }
    }
}
