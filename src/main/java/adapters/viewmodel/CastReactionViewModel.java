package adapters.viewmodel;

import entity.board.BoardPosition;
import entity.board.Direction;

import java.util.List;
import java.util.Set;

public record CastReactionViewModel(long revision, boolean canRespond, String status,
                                    List<Arrow> arrows, Set<Integer> mirrorHandIndices,
                                    Set<BoardPosition> mirrorDestinations) {
    public record Arrow(int x, int y, Direction direction) { }
}
