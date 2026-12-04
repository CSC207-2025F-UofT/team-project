package interface_adapter.simulation;

import use_case.scene.SceneViewData;
import use_case.scene.SceneViewData.HeightGrid;

import java.util.ArrayList;
import java.util.List;

/** Read-only display values for the Swing panels. */
public final class SimulationState {
    private final HeightGrid terrain;
    private final List<Ball> balls;
    private final String statusText;
    private final double simSpeed;
    private final double gravity;
    private final List<Obstacle> obstacles;

    private SimulationState(HeightGrid terrain, List<Ball> balls, String statusText, double simSpeed,
                            double gravity, List<Obstacle> obstacles) {
        this.terrain = terrain;
        this.balls = balls;
        this.statusText = statusText;
        this.simSpeed = simSpeed;
        this.gravity = gravity;
        this.obstacles = obstacles;
    }

    public static SimulationState from(SceneViewData scene, String status) {
        HeightGrid terrain = scene.getTerrain();
        String text = status.isEmpty() && terrain != null ? terrain.getName() : status;
        List<Obstacle> obstacles = new ArrayList<>();
        for (SceneViewData.ObstacleData obstacle : scene.getObstacles()) {
            obstacles.add(new Obstacle(obstacle));
        }
        return new SimulationState(terrain, toBalls(scene.getBalls()), text, scene.getSimSpeed(),
                scene.getGravity(), List.copyOf(obstacles));
    }

    SimulationState withFileStatus(String status) {
        return new SimulationState(terrain, balls, status, simSpeed, gravity, obstacles);
    }

    /** Same terrain with the balls moved, so the camera is not re-centred. */
    public SimulationState withBalls(List<SceneViewData.BallData> newBalls, String status) {
        return new SimulationState(terrain, toBalls(newBalls), status, simSpeed, gravity, obstacles);
    }

    /** Same terrain and balls at a new sim speed. */
    SimulationState withSimSpeed(double speed) {
        return new SimulationState(terrain, balls, statusText, speed, gravity, obstacles);
    }

    SimulationState withGravity(double acceleration) {
        return new SimulationState(terrain, balls, statusText, simSpeed, acceleration, obstacles);
    }

    public double getGravity() {
        return gravity;
    }

    private static List<Ball> toBalls(List<SceneViewData.BallData> data) {
        List<Ball> balls = new ArrayList<>();
        for (SceneViewData.BallData ball : data) {
            balls.add(new Ball(ball));
        }
        return List.copyOf(balls);
    }

    public String getStatusText() {
        return statusText;
    }

    /** Simulation seconds per real second. */
    public double getSimSpeed() {
        return simSpeed;
    }

    public boolean hasTerrain() {
        return terrain != null;
    }

    public boolean hasSameTerrain(SimulationState other) {
        return terrain == other.terrain;
    }

    public int getRows() {
        return terrain.getRows();
    }

    public int getCols() {
        return terrain.getCols();
    }

    public double getCellSize() {
        return terrain.getCellSize();
    }

    public double getHeight(int row, int col) {
        return terrain.getHeight(row, col);
    }

    public List<Ball> getBalls() {
        return balls;
    }

    /** Buildings and trees to draw. They do not move while the simulation runs. */
    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    /** A building or tree's position and size in metres. A tree's canopy diameter is its width. */
    public static final class Obstacle {
        public final boolean tree;
        public final double x;
        public final double y;
        public final double width;
        public final double depth;
        public final double base;
        public final double height;

        private Obstacle(SceneViewData.ObstacleData obstacle) {
            tree = obstacle.isTree();
            x = obstacle.getX();
            y = obstacle.getY();
            width = obstacle.getWidth();
            depth = obstacle.getDepth();
            base = obstacle.getBase();
            height = obstacle.getHeight();
        }
    }

    /** A ball's drawing coordinates, radius and RGB colour. */
    public static final class Ball {
        public final double x;
        public final double y;
        public final double z;
        public final double radius;
        public final int colour;

        private Ball(SceneViewData.BallData ball) {
            x = ball.getX();
            y = ball.getY();
            z = ball.getZ();
            radius = ball.getRadius();
            colour = ball.getColour();
        }
    }
}
