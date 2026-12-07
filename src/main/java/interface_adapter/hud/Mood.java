package interface_adapter.hud;

/**
 * How a character is feeling, which decides the expression on their
 * face. The player's mood is worked out from their stats (see
 * HudState.getMood()).
 */
public enum Mood {
    /** Everything is going well. */
    CHEERFUL,
    /** Nothing to worry about, nothing to celebrate. */
    OKAY,
    /** Energy is nearly gone. */
    WORN_OUT,
    /** Sanity is nearly gone. */
    FRAZZLED,
    /** Academic Survival is nearly gone. */
    WORRIED
}
