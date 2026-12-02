package data_access;

import entity.FocusSession;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import use_case.focus.FocusSessionRepository;

/** Reads legacy three-column records; new reward-eligible records add a fourth column. */
public class FocusSessionFileRepository implements FocusSessionRepository {
    private static final String REWARD_MARKER = "reward";
    private final Path filePath;

    public FocusSessionFileRepository(Path filePath) {
        this.filePath = filePath.toAbsolutePath();
    }

    @Override
    public void saveSessions(List<FocusSession> sessions) {
        StringBuilder text = new StringBuilder();
        for (FocusSession session : sessions) {
            text.append(session.getId()).append(',').append(session.getDurationSeconds())
                    .append(',').append(session.getCompletedAt());
            if (session.isRewardEligible()) {
                text.append(',').append(REWARD_MARKER);
            }
            text.append('\n');
        }
        try {
            AtomicFiles.replace(filePath, text.toString());
        } catch (IOException failure) {
            throw new IllegalStateException("Unable to save focus sessions.", failure);
        }
    }

    @Override
    public List<FocusSession> loadSessions() {
        try {
            List<FocusSession> sessions = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (String line : Files.readAllLines(filePath)) {
                String[] parts = line.split(",", -1);
                boolean eligible = parts.length == 4 && REWARD_MARKER.equals(parts[3]);
                if ((parts.length != 3 && !eligible) || !ids.add(parts[0])) {
                    throw new IllegalArgumentException("Invalid or duplicate session record.");
                }
                sessions.add(new FocusSession(parts[0], Integer.parseInt(parts[1]),
                        LocalDateTime.parse(parts[2]), eligible));
            }
            return sessions;
        } catch (NoSuchFileException missing) {
            return List.of();
        } catch (IOException | RuntimeException failure) {
            throw new IllegalStateException("Unable to load focus sessions.", failure);
        }
    }
}
