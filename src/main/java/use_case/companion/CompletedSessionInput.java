package use_case.companion;

import java.io.IOException;

/** Caller must notify only after a real focus session has completed. */
public interface CompletedSessionInput {
    boolean completedSession(String sessionId) throws IOException;
}
