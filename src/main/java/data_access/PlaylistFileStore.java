package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import use_case.music.PlaylistStorage;

/** UTF-8 playlist format: selected track on line one, then the imported file paths. */
public class PlaylistFileStore implements PlaylistStorage {
    private static final String BUILT_IN = "BUILT_IN";
    private final Path filePath;

    public PlaylistFileStore(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void savePlaylist(String selectedTrack, List<String> trackPaths) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(selectedTrack);
        lines.addAll(trackPaths);
        AtomicFiles.replace(filePath, String.join("\n", lines) + "\n");
    }

    @Override
    public List<String> loadPlaylist() throws IOException {
        try {
            List<String> lines = Files.readAllLines(filePath);
            return lines.isEmpty() ? List.of(BUILT_IN) : lines;
        } catch (NoSuchFileException missing) {
            return List.of(BUILT_IN);
        }
    }
}
