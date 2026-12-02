package data_access;

import entity.PaperLibrary;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps each user's saved papers, and their gene tags, after the app closes.
 *
 * <p>It works exactly like {@link InMemoryPaperLibraryDataAccess}, so every screen and use case
 * that uses that class keeps working unchanged. The only difference: every {@code saveLibrary}
 * call is also written to {@code <directory>/paper-library.txt}, and that file is read back when
 * the app starts.
 *
 * <p>Each line of the file is one record, with tab-separated, URL-encoded fields:
 * <pre>
 * PAPER  userId  url
 * TAG    userId  url  geneId
 * </pre>
 */
public class FilePaperLibraryDataAccess extends InMemoryPaperLibraryDataAccess {
    private static final String LIBRARY_FILE = "paper-library.txt";

    private final Path libraryFile;
    // Every library that has been saved, so the whole file can be rewritten on each save.
    private final Map<String, PaperLibrary> savedLibraries = new LinkedHashMap<>();

    /** @param directory where to keep the saved papers, e.g. data/papers (created if missing) */
    public FilePaperLibraryDataAccess(Path directory) {
        this.libraryFile = directory.resolve(LIBRARY_FILE);
        try {
            Files.createDirectories(directory);
            readLibraryFile();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not open the paper library in " + directory, e);
        }
    }

    @Override
    public void saveLibrary(String userId, PaperLibrary library) {
        super.saveLibrary(userId, library);
        savedLibraries.put(userId, library);
        writeLibraryFile();
    }

    // ---------- reading and writing paper-library.txt ----------

    private void readLibraryFile() throws IOException {
        if (!Files.exists(libraryFile)) {
            return;
        }
        final Map<String, PaperLibrary> loaded = new LinkedHashMap<>();
        final List<String[]> tags = new ArrayList<>();
        for (String line : Files.readAllLines(libraryFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            final String[] fields = decode(line.split("\t", -1));
            if ("PAPER".equals(fields[0]) && fields.length == 3) {
                loaded.computeIfAbsent(fields[1], user -> new PaperLibrary()).savePaper(fields[2]);
            } else if ("TAG".equals(fields[0]) && fields.length == 4) {
                tags.add(fields);
            }
        }
        // Tags are applied after every paper is loaded, since a tag needs its paper to be saved.
        for (String[] tag : tags) {
            final PaperLibrary library = loaded.get(tag[1]);
            try {
                if (library != null) {
                    library.addGeneTag(tag[2], tag[3]);
                }
            } catch (IllegalArgumentException badLine) {
                // A tag for a paper that isn't saved, or an empty gene id, is skipped.
            }
        }
        for (Map.Entry<String, PaperLibrary> entry : loaded.entrySet()) {
            super.saveLibrary(entry.getKey(), entry.getValue());
            savedLibraries.put(entry.getKey(), entry.getValue());
        }
    }

    private void writeLibraryFile() {
        final List<String> lines = new ArrayList<>();
        for (Map.Entry<String, PaperLibrary> entry : savedLibraries.entrySet()) {
            final String userId = entry.getKey();
            final PaperLibrary library = entry.getValue();
            for (String url : library.getSavedUrls()) {
                lines.add(encode("PAPER", userId, url));
                for (String geneId : library.getGeneTags(url)) {
                    lines.add(encode("TAG", userId, url, geneId));
                }
            }
        }
        try {
            // Write to a temporary file first, so a crash mid-write can't leave a half-written library.
            final Path temporary = libraryFile.resolveSibling(LIBRARY_FILE + ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, libraryFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the paper library", e);
        }
    }

    private static String encode(String... fields) {
        final List<String> encoded = new ArrayList<>();
        for (String field : fields) {
            encoded.add(URLEncoder.encode(field, StandardCharsets.UTF_8));
        }
        return String.join("\t", encoded);
    }

    private static String[] decode(String[] fields) {
        final String[] decoded = new String[fields.length];
        for (int i = 0; i < fields.length; i++) {
            decoded[i] = URLDecoder.decode(fields[i], StandardCharsets.UTF_8);
        }
        return decoded;
    }
}