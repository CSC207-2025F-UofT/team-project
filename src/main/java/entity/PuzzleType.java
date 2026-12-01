package entity;

public enum PuzzleType {
    TWO("2x2x2"),
    THREE("3x3x3"),
    FOUR("4x4x4"),
    FIVE("5x5x5"),
    SIX("6x6x6"),
    SEVEN("7x7x7"),
    SKEWB("Skewb"),
    MEGAMINX("Megaminx"),
    PYRAMINX("Pyraminx"),
    SQUARE_1("Square-1");

    private final String displayName;

    PuzzleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}