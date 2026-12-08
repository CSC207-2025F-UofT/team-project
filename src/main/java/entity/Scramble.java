package entity;

import java.time.LocalDate;


/** The daily scramble for one puzzle type, on one date (immutable) */
public class Scramble {
    private final PuzzleType puzzleType;
    private final LocalDate date;
    private final String moves;

    public Scramble(PuzzleType puzzleType, LocalDate date, String moves) {
        this.puzzleType = puzzleType;
        this.date = date;
        this.moves = moves;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMoves() {
        return moves;
    }


}
