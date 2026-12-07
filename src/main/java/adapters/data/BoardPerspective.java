package adapters.data;

import entity.board.Direction;
import entity.board.Directions;

/** A half-turn is its own inverse, so the same mapping works for input and display. */
public enum BoardPerspective {
    FIRST_PLAYER, SECOND_PLAYER;

    public static BoardPerspective fromStartingRow(int row) {
        return row == 0 ? SECOND_PLAYER : FIRST_PLAYER;
    }

    public int axisIndex(int index, int size) {
        return this == SECOND_PLAYER ? size - 1 - index : index;
    }

    public Direction orient(Direction direction) {
        return this == SECOND_PLAYER && direction != null ? Directions.reverse(direction) : direction;
    }
}
