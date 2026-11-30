package data_access;

import com.opencsv.CSVWriter;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Writes a whole CSV file without ever leaving it half-written.
 *
 * The rows go to a temporary file next to the real one first, and only a
 * finished file replaces the real one. If the app is closed or crashes in the
 * middle of a save, the real file still holds the last complete save, so the
 * app can always start again.
 */
final class SafeCsvWriter {

    private SafeCsvWriter() {
    }

    /**
     * Replaces the file's contents with the given rows.
     *
     * @param file the CSV file to replace
     * @param rows every row, header first
     * @throws IOException if the file can't be written; the old file is left untouched
     */
    static void writeAll(Path file, List<String[]> rows) throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (CSVWriter writer = new CSVWriter(new FileWriter(temp.toFile(), false))) {
            writer.writeAll(rows);
        }
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            // A few file systems can't swap files in one step; a normal replace is the next best thing.
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
