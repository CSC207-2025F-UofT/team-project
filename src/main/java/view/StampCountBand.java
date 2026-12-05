package view;

import java.awt.Color;

/** Ordered from untried to most stamped, as displayed in the map legend. */
enum StampCountBand {
    UNTRIED(0, "0", new Color(0xDDE1E4)),
    ONE(1, "1", new Color(0xA6CEE3)),
    TWO_TO_FOUR(2, "2–4", new Color(0x4292C6)),
    FIVE_OR_MORE(5, "5+", new Color(0x08519C));

    final String label;
    final Color color;
    private final int minimum;

    StampCountBand(int minimum, String label, Color color) {
        this.minimum = minimum;
        this.label = label;
        this.color = color;
    }

    static StampCountBand forCount(int count) {
        if (count >= FIVE_OR_MORE.minimum) {
            return FIVE_OR_MORE;
        }
        if (count >= TWO_TO_FOUR.minimum) {
            return TWO_TO_FOUR;
        }
        return count >= ONE.minimum ? ONE : UNTRIED;
    }
}
