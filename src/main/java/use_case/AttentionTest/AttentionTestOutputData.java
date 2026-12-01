package use_case.AttentionTest;

/**
 * The Output data for the Attention Test Use Case.
 */

public class AttentionTestOutputData {

    private final String username;

    private final int score;
    private final int missedTargets;
    private final int falseTargets;

    private final int activeSlotPosition;
    private final boolean goTarget;
    private final boolean targetVisible;

    // Private constructor (only Builder can construct this object)
    private AttentionTestOutputData(AttentionTestOutputDataBuilder builder) {
        this.username = builder.username;
        this.score = builder.score;
        this.missedTargets = builder.missedTargets;
        this.falseTargets = builder.falseTargets;
        this.activeSlotPosition = builder.activeSlotPosition;
        this.goTarget = builder.goTarget;
        this.targetVisible = builder.targetVisible;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public int getMissedTargets() {
        return missedTargets;
    }

    public int getFalseTargets() {
        return falseTargets;
    }

    public int getActiveSlotPosition() {
        return activeSlotPosition;
    }

    public boolean isGoTarget() {
        return goTarget;
    }

    public boolean isTargetVisible() {
        return targetVisible;
    }

    /**
     * The Output data Builder for the Attention Test Use Case.
     */
    public static class AttentionTestOutputDataBuilder {

        private final String username;

        private int score;
        private int missedTargets;
        private int falseTargets;

        private int activeSlotPosition;
        private boolean goTarget;
        private boolean targetVisible;

        public AttentionTestOutputDataBuilder(String username) {
            this.username = username;
        }

        public AttentionTestOutputDataBuilder score(int score) {
            this.score = score;
            return this;
        }

        public AttentionTestOutputDataBuilder missedTargets(int missedTargets) {
            this.missedTargets = missedTargets;
            return this;
        }

        public AttentionTestOutputDataBuilder falseTargets(int falseTargets) {
            this.falseTargets = falseTargets;
            return this;
        }

        public AttentionTestOutputDataBuilder activeSlotPosition(int activeSlotPosition) {
            this.activeSlotPosition = activeSlotPosition;
            return this;
        }

        public AttentionTestOutputDataBuilder goTarget(boolean goTarget) {
            this.goTarget = goTarget;
            return this;
        }

        public AttentionTestOutputDataBuilder targetVisible(boolean targetVisible) {
            this.targetVisible = targetVisible;
            return this;
        }

        public AttentionTestOutputData build() {
            return new AttentionTestOutputData(this);
        }
    }
}