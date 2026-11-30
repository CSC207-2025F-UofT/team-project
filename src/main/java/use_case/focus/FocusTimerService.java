package use_case.focus;

public class FocusTimerService {
    private int durationSeconds = 25 * 60;
    private int remainingSeconds = durationSeconds;

    private int state = TimerState.READY;

    public void setDuration(int minutes) {
        if (minutes < 1 || minutes > 1440) {
            throw new IllegalArgumentException("Invalid duration.");
        }
        if (state == TimerState.RUNNING || state == TimerState.PAUSED) {
            throw new IllegalStateException("Reset the timer first.");
        }
        durationSeconds = minutes * 60;
        reset();
    }

    public void start() {
        if (state == TimerState.READY || state == TimerState.COMPLETED) {
            remainingSeconds = durationSeconds;
            state = TimerState.RUNNING;
        }
    }

    public void pause() {
        if (state == TimerState.RUNNING) {
            state = TimerState.PAUSED;
        }
    }

    public void resume() {
        if (state == TimerState.PAUSED) {
            state = TimerState.RUNNING;
        }
    }

    public void reset() {
        remainingSeconds = durationSeconds;
        state = TimerState.READY;
    }

    public void tick() {
        if (state != TimerState.RUNNING) {
            return;
        }
        remainingSeconds--;
        if (remainingSeconds == 0) {
            state = TimerState.COMPLETED;
        }
    }

    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public int getState() {
        return state;
    }
}
