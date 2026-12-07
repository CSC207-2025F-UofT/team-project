package data_access;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SafeCsvWriterTest {

    @TempDir
    Path folder;

    @Test
    void replacesTheWholeFile() throws IOException {
        Path file = folder.resolve("data.csv");
        Files.writeString(file, "old contents that should disappear\n");

        SafeCsvWriter.writeAll(file, List.of(new String[] {"a", "b"}, new String[] {"1", "2"}));

        assertEquals(List.of("\"a\",\"b\"", "\"1\",\"2\""), Files.readAllLines(file));
        assertFalse(Files.exists(folder.resolve("data.csv.tmp")));
    }
}
