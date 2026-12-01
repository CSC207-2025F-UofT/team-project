package usecase.resolvecast;

import entity.board.BoardPosition;
import java.util.List;

public record ResolveCastResult(BoardPosition origin, List<Step> steps,
                                List<BoardPosition> loopKnockouts, boolean loop) {
    public ResolveCastResult {
        steps = List.copyOf(steps);
        loopKnockouts = List.copyOf(loopKnockouts);
    }

    public record Step(BoardPosition position, boolean hit) { }
}
