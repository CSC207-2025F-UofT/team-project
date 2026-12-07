package usecase.resolvecast;

import entity.board.BoardPosition;
import java.util.List;
import java.util.stream.Stream;

public record ResolveCastResult(BoardPosition origin, List<Step> steps,
                                List<BoardPosition> loopKnockouts, boolean loop) {
    public ResolveCastResult {
        steps = List.copyOf(steps);
        loopKnockouts = List.copyOf(loopKnockouts);
    }

    public record Step(BoardPosition position, boolean hit, List<List<BoardPosition>> shockwave) {
        public Step {
            shockwave = shockwave.stream().map(List::copyOf).toList();
        }

        public boolean hasImpact() {
            return hit || !shockwave.isEmpty();
        }

        Stream<BoardPosition> affectedTiles() {
            return Stream.concat(Stream.of(position), shockwave.stream().flatMap(List::stream));
        }

        public Step(BoardPosition position, boolean hit) {
            this(position, hit, List.of());
        }
    }
}
