package use_case.focus;
import entity.FocusSession;
import java.util.ArrayList;
import java.util.List;

public class FocusTimerService {
    private int durationSeconds = 25 * 60;
    private int remainingSeconds = durationSeconds;

    private int state = TimerState.READY;

    private final List<FocusSession> sessions =
            new ArrayList<>();

    private final FocusSessionRepository repository;

    public FocusTimerService() {
        this.repository = null;
    }

    public FocusTimerService(
            FocusSessionRepository repository) {
        this.repository = repository;
        sessions.addAll(repository.loadSessions());
    }

    public void setDuration(int minutes) {
        if (minutes < 1 || minutes > 1440) {
            throw new IllegalArgumentException(
                    "Invalid duration.");
        }
        if (state == TimerState.RUNNING
                || state == TimerState.PAUSED) {
            throw new IllegalStateException(
                    "Reset the timer first.");
        }
        durationSeconds = minutes * 60;
        reset();
    }

    public void start() {
        if (state == TimerState.READY
                || state == TimerState.COMPLETED) {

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
            FocusSession session =
                    new FocusSession(durationSeconds);
            sessions.add(session);

            if (repository != null) {
                repository.saveSessions(sessions);
            }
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

    public List<FocusSession> getSessions() {
        return new ArrayList<>(sessions);
    }
}