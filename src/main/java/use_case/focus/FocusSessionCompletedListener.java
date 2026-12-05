package use_case.focus;

import entity.FocusSession;

/** Receives a newly completed session after its history has been saved, if configured. */
@FunctionalInterface
public interface FocusSessionCompletedListener {
    void sessionCompleted(FocusSession session);
}
