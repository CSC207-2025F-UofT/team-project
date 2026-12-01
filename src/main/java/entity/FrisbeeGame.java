package entity;

public class FrisbeeGame {

    public static final double PET_RADIUS = 35;
    public static final double FRISBEE_RADIUS = 18;

    private static final double INITIAL_SPEED = 100;

    private double petX;
    private double petY;
    private double frisbeeX;
    private double frisbeeY;

    private boolean paused = true;
    private boolean gameOver;

    public FrisbeeGame(double petX, double petY,
                       double frisbeeX, double frisbeeY) {
        this.petX = petX;
        this.petY = petY;
        this.frisbeeX = frisbeeX;
        this.frisbeeY = frisbeeY;
    }

    public void moveFrisbee(double x, double y) {
        if (paused || gameOver) {
            return;
        }

        frisbeeX = x;
        frisbeeY = y;

        checkCollision();
    }

    public void update(double elapsedSeconds) {
        if (!Double.isFinite(elapsedSeconds) || elapsedSeconds < 0) {
            throw new IllegalArgumentException(
                    "Elapsed time must be finite and non-negative.");
        }

        if (paused || gameOver) {
            return;
        }

        checkCollision();

        if (gameOver) {
            return;
        }

        double dx = frisbeeX - petX;
        double dy = frisbeeY - petY;
        double distance = Math.hypot(dx, dy);

        // Stop at contact instead of moving through the frisbee.
        double distanceToContact =
                distance - PET_RADIUS - FRISBEE_RADIUS;

        double movement = Math.min(
                INITIAL_SPEED * elapsedSeconds,
                distanceToContact
        );

        petX += dx / distance * movement;
        petY += dy / distance * movement;

        if (movement >= distanceToContact) {
            gameOver = true;
        }
    }

    private void checkCollision() {
        double distance = Math.hypot(
                frisbeeX - petX,
                frisbeeY - petY
        );

        if (distance <= PET_RADIUS + FRISBEE_RADIUS) {
            gameOver = true;
        }
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        if (!gameOver) {
            paused = false;
        }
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