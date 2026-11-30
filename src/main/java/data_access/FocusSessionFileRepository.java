package data_access;

import entity.FocusSession;
import use_case.focus.FocusSessionRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FocusSessionFileRepository
        implements FocusSessionRepository {

    private final Path filePath;

    public FocusSessionFileRepository(Path filePath) {
        this.filePath = filePath.toAbsolutePath();
    }

    @Override
    public void saveSessions(List<FocusSession> sessions) {

        List<String> lines = new ArrayList<>();

        for (FocusSession session : sessions) {

            String line = session.getId() + ","
                    + session.getDurationSeconds() + ","
                    + session.getCompletedAt();

            lines.add(line);
        }

        try {
            Files.createDirectories(filePath.getParent());

            Path tempFile = Files.createTempFile(
                    filePath.getParent(),
                    "focus_sessions", ".tmp");

            try {
                Files.write(tempFile, lines);

                Files.move(tempFile, filePath,
                        StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tempFile);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save focus sessions.", e);
        }
    }

    @Override
    public List<FocusSession> loadSessions() {

        List<FocusSession> sessions = new ArrayList<>();

        if (Files.notExists(filePath)) {
            return sessions;
        }

        try {
            List<String> lines =
                    Files.readAllLines(filePath);

            for (String line : lines) {

                String[] parts = line.split(",");

                if (parts.length != 3) {
                    throw new IllegalArgumentException(
                            "Invalid session record.");
                }

                String id = parts[0];

                int durationSeconds =
                        Integer.parseInt(parts[1]);

                LocalDateTime completedAt =
                        LocalDateTime.parse(parts[2]);

                sessions.add(new FocusSession(
                        id, durationSeconds, completedAt));
            }

        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException(
                    "Unable to load focus sessions.", e);
        }

        return sessions;
    }
}
