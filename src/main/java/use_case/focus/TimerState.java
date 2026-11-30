package use_case.focus;

public class TimerState {
    public static final int READY = 0;
    public static final int RUNNING = 1;
    public static final int PAUSED = 2;
    public static final int COMPLETED = 3;

    private TimerState() {
    }
}
