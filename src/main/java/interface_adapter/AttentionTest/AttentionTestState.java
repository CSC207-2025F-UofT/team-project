package interface_adapter.AttentionTest;

/**
 * The state for the Attention View Model.
 */

public class AttentionTestState {

    private String username = "";
    private boolean Target = false;

    private int score = 0;
    private int missedTargets = 0;
    private int falseTargets = 0;

    private int activeSlot = -1;

    private boolean targetVisible = false;

    private AttentionTestGameState gameState = AttentionTestGameState.PLAY;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getMissedTargets() {
        return missedTargets;
    }

    public void setMissedTargets(int missedTargets) {
        this.missedTargets = missedTargets;
    }

    public int getFalseTargets() {
        return falseTargets;
    }

    public void setFalseTargets(int falseTargets) {
        this.falseTargets = falseTargets;
    }

    public int getActiveSlot() {
        return activeSlot;
    }

    public void setActiveSlot(int activeSlot) {
        this.activeSlot = activeSlot;
    }

    public boolean isTargetVisible() {
        return targetVisible;
    }

    public void setTargetVisible(boolean targetVisible) {
        this.targetVisible = targetVisible;
    }

    public boolean isTarget() {
        return Target;
    }

    public void setTarget(boolean target) {
        Target = target;
    }

    public AttentionTestGameState getGameState() {
        return gameState;
    }

    public void setGameState(AttentionTestGameState gameState) {
        this.gameState = gameState;
    }
}
