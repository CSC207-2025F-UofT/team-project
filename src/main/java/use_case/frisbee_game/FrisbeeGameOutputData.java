package use_case.frisbee_game;

public class FrisbeeGameOutputData {

    private final double petX;
    private final double petY;
    private final double frisbeeX;
    private final double frisbeeY;
    private final boolean paused;
    private final boolean gameOver;

    public FrisbeeGameOutputData(
            double petX, double petY,
            double frisbeeX, double frisbeeY,
            boolean paused, boolean gameOver) {
        this.petX = petX;
        this.petY = petY;
        this.frisbeeX = frisbeeX;
        this.frisbeeY = frisbeeY;
        this.paused = paused;
        this.gameOver = gameOver;
    }

    public double getPetX() {
        return petX;
    }

    public double getPetY() {
        return petY;
    }

    public double getFrisbeeX() {
        return frisbeeX;
    }

    public double getFrisbeeY() {
        return frisbeeY;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}