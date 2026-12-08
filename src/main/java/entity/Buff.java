package entity;

/** A temporary modifier applied to a specific gameplay activity. */
public final class Buff {

    private final String kind;
    private final double difficultyModifier;

    public Buff(String kind, double difficultyModifier) {
        this.kind = kind;
        this.difficultyModifier = difficultyModifier;
    }

    public String getKind() {
        return kind;
    }

    public double getDifficultyModifier() {
        return difficultyModifier;
    }
}
