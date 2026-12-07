package adapters.viewmodel;

import entity.board.BoardPosition;
import entity.board.Direction;

import java.util.List;
import java.util.Set;

public record CastReactionViewModel(long revision, boolean canRespond, String status,
                                    List<Arrow> arrows, Set<Integer> mirrorHandIndices,
                                    Set<BoardPosition> mirrorDestinations, Set<Integer> redirectHandIndices,
                                    Set<Integer> deflectHandIndices, List<Reaction> reactions) {
    public record Reaction(int id, String name, String owner, BoardPosition tile,
                           Direction direction, Integer target, boolean negated) { }

    /** Tile coordinates identify the shared board square. Direction is relative to the viewer. */
    public record Arrow(int x, int y, Direction direction) { }
}
