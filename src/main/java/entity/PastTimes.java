package entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** One user's past solves, ordered oldest first (immutable). */
public class PastTimes {
    private final List<Solve> solves;

    public PastTimes(List<Solve> solves) {
        List<Solve> sorted = new ArrayList<>(solves);
        sorted.sort(Comparator.comparing(solve -> solve.getScramble().getDate()));
        this.solves = Collections.unmodifiableList(sorted);
    }

    /**
     * @param fromInclusive earliest solve date to keep, or null to keep every date
     * @return the solves of the given puzzle type on or after fromInclusive
     */
    public PastTimes filter(PuzzleType puzzleType, LocalDate fromInclusive) {
        List<Solve> matching = new ArrayList<>();
        for (Solve solve : solves) {
            Scramble scramble = solve.getScramble();
            if (scramble.getPuzzleType() == puzzleType
                    && (fromInclusive == null || !scramble.getDate().isBefore(fromInclusive))) {
                matching.add(solve);
            }
        }
        return new PastTimes(matching);
    }

    public List<Solve> getSolves() {
        return solves;
    }
}
