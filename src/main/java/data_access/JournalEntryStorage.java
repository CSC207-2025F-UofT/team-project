package data_access;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Properties;
import javax.imageio.ImageIO;
import view.journal.JournalEntryView.Contents;

/** Stores each quest's journal text and optional photo together in one file. */
public final class JournalEntryStorage {
    private final Path directory;

    public JournalEntryStorage(Path directory) {
        this.directory = directory;
    }

    public Contents load(String questId) throws IOException {
        Properties entry = new Properties();
        try (InputStream input = Files.newInputStream(entryPath(questId))) {
            entry.load(input);
            String encodedPhoto = entry.getProperty("photo");
            BufferedImage photo = null;
            if (encodedPhoto != null) {
                photo = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(encodedPhoto)));
                if (photo == null) {
                    throw new IOException("The saved photo could not be read.");
                }
            }
            return new Contents(entry.getProperty("entry", ""), entry.getProperty("notes", ""), photo);
        } catch (NoSuchFileException exception) {
            return new Contents("", "", null);
        } catch (IllegalArgumentException exception) {
            throw new IOException("The saved entry could not be read.", exception);
        }
    }

    public void save(String questId, Contents contents) throws IOException {
        Properties entry = new Properties();
        entry.setProperty("entry", contents.entry);
        entry.setProperty("notes", contents.notes);
        if (contents.photo != null) {
            ByteArrayOutputStream photo = new ByteArrayOutputStream();
            if (!ImageIO.write(contents.photo, "png", photo)) {
                throw new IOException("The photo could not be encoded.");
            }
            entry.setProperty("photo", Base64.getEncoder().encodeToString(photo.toByteArray()));
        }

        Files.createDirectories(directory);
        Path temporaryEntry = Files.createTempFile(directory, "entry-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporaryEntry)) {
                entry.store(output, null);
            }
            Files.move(temporaryEntry, entryPath(questId), StandardCopyOption.ATOMIC_MOVE,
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
