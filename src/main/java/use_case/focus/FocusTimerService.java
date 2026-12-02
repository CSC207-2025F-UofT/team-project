package use_case.focus;

import entity.FocusSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** Monotonic countdown and durable completion; Swing callbacks only prompt an update. */
public class FocusTimerService implements FocusTimerInputBoundary {
    private static final long NANOS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);

    private final List<FocusSession> sessions = new ArrayList<>();
    private final FocusSessionRepository repository;
    private final FocusSessionCompletedListener completedListener;
    private final LongSupplier nanoTime;
    private int durationSeconds = 25 * 60;
    private long remainingNanos = TimeUnit.SECONDS.toNanos(durationSeconds);
    private long runningSince;
    private int state = TimerState.READY;
    private FocusSession pendingSave;

    public FocusTimerService() {
        this(System::nanoTime);
    }

    public FocusTimerService(LongSupplier nanoTime) {
        this(null, null, nanoTime);
    }

    public FocusTimerService(FocusSessionRepository repository) {
        this(repository, null);
    }

    public FocusTimerService(FocusSessionRepository repository, FocusSessionCompletedListener completedListener) {
        this(repository, completedListener, System::nanoTime);
    }

    public FocusTimerService(FocusSessionRepository repository, FocusSessionCompletedListener completedListener,
            LongSupplier nanoTime) {
        this(repository, completedListener, nanoTime, repository == null ? List.of() : repository.loadSessions());
    }

    /** Use history already read by the startup thread; a null store is a temporary session. */
    public FocusTimerService(FocusSessionRepository repository, List<FocusSession> history,
            FocusSessionCompletedListener completedListener) {
        this(repository, completedListener, System::nanoTime, history);
    }

    private FocusTimerService(FocusSessionRepository repository, FocusSessionCompletedListener completedListener,
            LongSupplier nanoTime, List<FocusSession> history) {
        this.repository = repository;
        this.completedListener = completedListener;
        this.nanoTime = Objects.requireNonNull(nanoTime);
        sessions.addAll(history);
    }

    @Override
    public void setDuration(int minutes) {
        if (minutes < 1 || minutes > 1440) {
            throw new IllegalArgumentException("Invalid duration.");
        }
        if (state == TimerState.RUNNING || state == TimerState.PAUSED) {
            throw new IllegalStateException("Reset the timer first.");
        }
        verifyNoPendingSave();
        durationSeconds = minutes * 60;
        reset();
    }

    @Override
    public void start() {
        verifyNoPendingSave();
        if (state == TimerState.READY || state == TimerState.COMPLETED) {
            remainingNanos = TimeUnit.SECONDS.toNanos(durationSeconds);
            beginRunning();
        }
    }

    @Override
    public void pause() {
        if (state == TimerState.RUNNING) {
            remainingNanos = timeLeft();
            if (remainingNanos == 0) {
                complete();
            } else {
                state = TimerState.PAUSED;
            }
        }
    }

    @Override
    public void resume() {
        if (state == TimerState.PAUSED) {
            beginRunning();
        }
    }

    @Override
    public void reset() {
        verifyNoPendingSave();
        state = TimerState.READY;
        remainingNanos = TimeUnit.SECONDS.toNanos(durationSeconds);
    }

    @Override
    public void tick() {
        if (state == TimerState.RUNNING && timeLeft() == 0) {
            complete();
        }
    }

    @Override
    public boolean hasPendingSave() {
        return pendingSave != null;
    }

    @Override
    public void retrySave() {
        if (pendingSave == null) {
            return;
        }
        FocusSession session = pendingSave;
        if (repository != null) {
            List<FocusSession> next = new ArrayList<>(sessions);
            next.add(session);
            repository.saveSessions(next);
        }
        sessions.add(session);
        pendingSave = null;
        if (session.isRewardEligible()) {
            try {
                completedListener.sessionCompleted(session);
            } catch (RuntimeException failure) {
                throw new FocusCompletionNotificationException(failure);
            }
        }
    }

    @Override
    public int getRemainingSeconds() {
        return (int) ((timeLeft() + NANOS_PER_SECOND - 1) / NANOS_PER_SECOND);
    }

    @Override
    public int getDurationSeconds() {
        return durationSeconds;
    }

    @Override
    public int getState() {
        return state;
    }

    @Override
    public List<FocusSession> getSessions() {
        return List.copyOf(sessions);
    }

    private void beginRunning() {
        runningSince = nanoTime.getAsLong();
        state = TimerState.RUNNING;
    }

    private long timeLeft() {
        if (state != TimerState.RUNNING) {
            return remainingNanos;
        }
        return Math.max(0, remainingNanos - (nanoTime.getAsLong() - runningSince));
    }

    private void complete() {
        remainingNanos = 0;
        state = TimerState.COMPLETED;
        pendingSave = new FocusSession(durationSeconds, repository != null && completedListener != null);
        retrySave();
    }

    private void verifyNoPendingSave() {
        if (hasPendingSave()) {
            throw new IllegalStateException("Retry saving the completed focus session first.");
        }
    }
}
