package use_case.focus;

import entity.FocusSession;
import java.util.List;

/** Timer actions and read-only state used by the Swing views. */
public interface FocusTimerInputBoundary {
    void setDuration(int minutes);

    void start();

    void pause();

    void resume();

    void reset();

    void tick();

    boolean hasPendingSave();

    void retrySave();

    int getRemainingSeconds();

    int getDurationSeconds();

    int getState();

    List<FocusSession> getSessions();
}
