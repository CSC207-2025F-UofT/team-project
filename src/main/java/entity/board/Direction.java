package entity.board;

public enum Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    UPRIGHT,
    DOWNRIGHT,
    UPLEFT,
    DOWNLEFT;

    public int reach(int range) {
        return Directions.isDiagonal(this) ? Math.max(0, range - 1) : range;
    }
}

