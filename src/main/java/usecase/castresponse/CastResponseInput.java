package usecase.castresponse;

import entity.board.Direction;

/** The hand index is relative to the snapshot at revision. */
public record CastResponseInput(int handIndex, int x, int y, Direction direction, long revision, Integer target) {
    public CastResponseInput(int handIndex, int x, int y, Direction direction, long revision) {
        this(handIndex, x, y, direction, revision, null);
    }
}
