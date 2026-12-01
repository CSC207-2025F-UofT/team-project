package yuhangusecase.castspell;

import entity.board.Direction;

public class CastInputData {
    private final String playerName;
    private final int x;
    private final int y;
    private final int spellIndex;
    private final Direction direction;
    private final long revision;

    public CastInputData(String playerName, int x, int y,
                         int spellIndex, Direction direction, long revision) {
        this.playerName = playerName;
        this.x = x;
        this.y = y;
        this.spellIndex = spellIndex;
        this.direction = direction;
        this.revision = revision;
    }

    public long getRevision() { return revision; }

    public String getPlayerName() {
        return playerName;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getSpellIndex() {
        return spellIndex;
    }

    public Direction getDirection() {
        return direction;
    }
}
