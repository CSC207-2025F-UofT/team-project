package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AtomicFilesTest {
    @TempDir
    private Path directory;

    @Test
    void failedReplacementKeepsTheOriginalTargetAndDiscardsTemporaryFile() throws Exception {
        Path target = Files.createDirectory(directory.resolve("existing"));
        Path original = target.resolve("original");
        Files.writeString(original, "keep");
        assertThrows(IOException.class, () -> AtomicFiles.replace(target, "replacement"));
        assertEquals("keep", Files.readString(original));
        try (var paths = Files.list(directory)) {
            assertEquals(1, paths.count());
        }
    }
}
