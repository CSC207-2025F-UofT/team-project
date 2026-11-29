package data_access;

import entity.JournalEntry;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Optional;
import java.util.Properties;
import use_case.journal.JournalEntryDataAccessInterface;

/** Stores each quest's journal text and optional photo together in one file. */
public final class JournalEntryStorage implements JournalEntryDataAccessInterface {
    private final Path directory;

    public JournalEntryStorage(Path directory) {
        this.directory = directory;
    }

    @Override
    public Optional<JournalEntry> find(String questId) throws IOException {
        Properties entry = new Properties();
        try (InputStream input = Files.newInputStream(entryPath(questId))) {
            entry.load(input);
            String encodedPhoto = entry.getProperty("photo");
            byte[] photo = encodedPhoto == null ? null : Base64.getDecoder().decode(encodedPhoto);
            return Optional.of(new JournalEntry(questId,
                    entry.getProperty("entry", ""), photo));
        } catch (NoSuchFileException exception) {
            return Optional.empty();
        } catch (IllegalArgumentException exception) {
            throw new IOException("The saved entry could not be read.", exception);
        }
    }

    @Override
    public void save(JournalEntry journalEntry) throws IOException {
        Properties entry = new Properties();
        entry.setProperty("entry", journalEntry.getEntry());
        byte[] photo = journalEntry.getPhoto();
        if (photo != null) {
            entry.setProperty("photo", Base64.getEncoder().encodeToString(photo));
        }

        Files.createDirectories(directory);
        Path temporaryEntry = Files.createTempFile(directory, "entry-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporaryEntry)) {
                entry.store(output, null);
            }
            Files.move(temporaryEntry, entryPath(journalEntry.getQuestId()), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryEntry);
        }
    }

    private Path entryPath(String questId) {
        String filename = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(questId.getBytes(StandardCharsets.UTF_8));
        return directory.resolve(filename + ".properties");
    }
}
