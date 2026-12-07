package entity;

import entity.board.Direction;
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
                               List<String> spellNames, String sorceryOwner, Direction facing,
                               boolean moved, boolean cast, boolean stunned) {
        public TileSnapshot(int x, int y, String characterName, String characterOwnerName,
                            Integer characterHp, String sorceryName, List<String> spellNames) {
            this(x, y, characterName, characterOwnerName, characterHp, sorceryName, spellNames,
                    null, null, false, false, false);
        }

        public TileSnapshot {
            spellNames = spellNames == null ? List.of() : List.copyOf(spellNames);
        }
    }
}
