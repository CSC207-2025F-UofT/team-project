package data_access;

import use_case.LibraryStorageException;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * A text file that several running copies of the app can share safely.
 *
 * <p>Every read and every change holds a lock on {@code <file>.lock}, so two copies never write at
 * the same time. A change always starts from what is on disk right now (not from an older copy
 * in memory), so it can't erase what another copy saved. The new text is written to a temporary
 * file and then moved over the old one, so a failed write leaves the old file untouched.
 */
class LockedTextFile {
    // Java does not allow two overlapping OS locks inside one program, so copies in the same
    // program (for example two stores in one test) also wait on this.
    private static final Object JVM_LOCK = new Object();

    private final Path file;
    private final Path lockFile;

    LockedTextFile(Path file) {
        this.file = file.toAbsolutePath().normalize();
        this.lockFile = this.file.resolveSibling(this.file.getFileName() + ".lock");
    }

    /**
     * Creates the folder if it is missing, and checks that the app can write to it.
     *
     * @param what a name for the folder in error messages, e.g. "saved papers"
     * @throws LibraryStorageException naming the folder, if it can't be used
     */
    static Path prepareFolder(Path directory, String what) {
        final Path folder = directory.toAbsolutePath().normalize();
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new LibraryStorageException("Could not open the " + what + " folder:\n" + folder, e);
        }
        if (!Files.isWritable(folder)) {
            throw new LibraryStorageException("The " + what + " folder can't be written to:\n" + folder, null);
        }
        return folder;
    }

    Path getPath() {
        return file;
    }

    /** Joins the fields into one line: URL-encoded, so tabs and newlines inside a field are safe. */
    static String encodeLine(String... fields) {
        final List<String> encoded = new ArrayList<>();
        for (String field : fields) {
            encoded.add(URLEncoder.encode(field, StandardCharsets.UTF_8));
        }
        return String.join("\t", encoded);
    }

    /** Splits a line made by {@link #encodeLine} back into its fields. */
    static String[] decodeLine(String line) {
        final String[] fields = line.split("\t", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = URLDecoder.decode(fields[i], StandardCharsets.UTF_8);
        }
        return fields;
    }

    /** Returns the file's lines, or an empty list if it doesn't exist yet. */
    List<String> read() throws IOException {
        synchronized (JVM_LOCK) {
            try (FileChannel channel = openLock(); FileLock ignored = channel.lock()) {
                return readUnlocked();
            }
        }
    }

    /** Reads the file, lets {@code change} turn its lines into new lines, and writes them back. */
    void update(UnaryOperator<List<String>> change) throws IOException {
        synchronized (JVM_LOCK) {
            try (FileChannel channel = openLock(); FileLock ignored = channel.lock()) {
                write(change.apply(readUnlocked()));
            }
        }
    }

    /** Puts the finished temporary file in place of the real one. Tests override this to fail. */
    void replace(Path temporary, Path target) throws IOException {
        try {
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private FileChannel openLock() throws IOException {
        return FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
    }

    private List<String> readUnlocked() throws IOException {
        try {
            return new ArrayList<>(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        }
    }

    private void write(List<String> lines) throws IOException {
        Path temporary = null;
        try {
            temporary = Files.createTempFile(file.getParent(), file.getFileName() + "-", ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            replace(temporary, file);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Keep the original error, if there was one.
                }
            }
        }
    }
}