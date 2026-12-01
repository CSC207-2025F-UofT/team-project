package yuhangusecase.castspell;

import entity.board.Direction;

public class CastOutputData {
    private final String playerName;
    private final int x;
    private final int y;
    private final int spellIndex;
    private final String spellName;
    private final Direction direction;

    public CastOutputData(String playerName, int x, int y,
                          int spellIndex, String spellName, Direction direction) {
        this.playerName = playerName;
        this.x = x;
        this.y = y;
        this.spellIndex = spellIndex;
        this.spellName = spellName;
        this.direction = direction;
    }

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

    public String getSpellName() {
        return spellName;
    }

    public Direction getDirection() {
        return direction;
    }
}
