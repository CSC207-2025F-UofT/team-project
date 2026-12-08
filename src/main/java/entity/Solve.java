package entity;



/** One user's completed solve of a daily scramble (immutable). */
public class Solve {
    private final String username;
    private final Scramble scramble;
    /** solveTime is the time taken to complete the solve, in milliseconds */
    private final long solveTime;

    public Solve(String username, Scramble scramble, long solveTime) {
        this.username = username;
        this.scramble = scramble;
        this.solveTime = solveTime;
    }

    public String getUsername() {
        return username;
    }

    public Scramble getScramble() {
        return scramble;
    }

    public long getSolveTime() {
        return solveTime;
    }

}
