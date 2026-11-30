package use_case.focus;
import entity.FocusSession;
import java.util.List;

public interface FocusSessionRepository {
    void saveSessions(List<FocusSession> sessions);

    List<FocusSession> loadSessions();
}
