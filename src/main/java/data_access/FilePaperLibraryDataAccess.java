package data_access;

import entity.PaperLibrary;
import use_case.LibraryStorageException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps each user's saved papers, and their gene tags, in {@code <directory>/paper-library.txt}.
 *
 * <p>It can be used anywhere {@link InMemoryPaperLibraryDataAccess} is, but it keeps nothing in
 * memory between calls:
 * <ul>
 *   <li>{@code loadLibrary} reads the file each time and returns a new copy, so editing that copy
 *       changes nothing until {@code saveLibrary} succeeds.</li>
 *   <li>{@code saveLibrary} works out what the caller changed since loading (papers added or
 *       removed, tags added) and applies only those changes to what is on disk right now. So when
 *       two copies of the app are open, neither one erases what the other saved, even for the same
 *       account.</li>
 *   <li>If writing fails, the file keeps its last saved state, and the same save can be retried.</li>
 * </ul>
 *
 * <p>Each line of the file is one record, with tab-separated, URL-encoded fields:
 * <pre>
 * PAPER  userId  url
 * TAG    userId  url  geneId
 * </pre>
 */
public class FilePaperLibraryDataAccess extends InMemoryPaperLibraryDataAccess {
    static final String LIBRARY_FILE = "paper-library.txt";

    private final LockedTextFile libraryFile;
    // For each library handed out by loadLibrary: what it looked like then (or when last saved).
    // Comparing against this tells saveLibrary what the caller changed.
    private final Map<PaperLibrary, PaperLibrary> handedOut = new WeakHashMap<>();

    /**
     * @param directory where to keep the saved papers, e.g. data/papers (created if missing)
     * @throws LibraryStorageException naming the folder, if it can't be used
     */
    public FilePaperLibraryDataAccess(Path directory) {
        this(new LockedTextFile(LockedTextFile.prepareFolder(directory, "saved papers").resolve(LIBRARY_FILE)));
    }

    /** Lets tests give a file that fails on purpose. */
    FilePaperLibraryDataAccess(LockedTextFile libraryFile) {
        this.libraryFile = libraryFile;
        readAll(); // Fails now, at startup, if the file can't be read.
    }

    @Override
    public synchronized PaperLibrary loadLibrary(String userId) {
        final PaperLibrary library = readAll().getOrDefault(userId, new PaperLibrary());
        handedOut.put(library, copyOf(library));
        return library;
    }

    @Override
    public synchronized void saveLibrary(String userId, PaperLibrary library) {
        // A library that didn't come from loadLibrary counts as edits to an empty library.
        final PaperLibrary before = handedOut.getOrDefault(library, new PaperLibrary());
        try {
            libraryFile.update(lines -> {
                final Map<String, PaperLibrary> all = parse(lines);
                applyChanges(before, library, all.computeIfAbsent(userId, id -> new PaperLibrary()));
                return format(all);
            });
        } catch (IOException e) {
            throw new LibraryStorageException("Could not save your papers to:\n" + libraryFile.getPath(), e);
        }
        // Only now that the file is written does this become the starting point for the next save.
        handedOut.put(library, copyOf(library));
    }

    /** Applies what changed from {@code before} to {@code after} onto {@code onDisk}. */
    private static void applyChanges(PaperLibrary before, PaperLibrary after, PaperLibrary onDisk) {
        for (String url : before.getSavedUrls()) {
            if (!after.containsPaper(url)) {
                onDisk.removePaper(url);
            }
        }
        for (String url : after.getSavedUrls()) {
            if (!before.containsPaper(url)) {
                onDisk.savePaper(url);
            }
            for (String geneId : after.getGeneTags(url)) {
                // Skip tags on a paper another copy of the app has removed since.
                if (!before.getGeneTags(url).contains(geneId) && onDisk.containsPaper(url)) {
                    onDisk.addGeneTag(url, geneId);
                }
            }
        }
    }

    private static PaperLibrary copyOf(PaperLibrary library) {
        final PaperLibrary copy = new PaperLibrary();
        for (String url : library.getSavedUrls()) {
            copy.savePaper(url);
            for (String geneId : library.getGeneTags(url)) {
                copy.addGeneTag(url, geneId);
            }
        }
        return copy;
    }

    // ---------- reading and writing paper-library.txt ----------

    private Map<String, PaperLibrary> readAll() {
        try {
            return parse(libraryFile.read());
        } catch (IOException e) {
            throw new LibraryStorageException("Could not read your saved papers from:\n" + libraryFile.getPath(), e);
        }
    }

    private static Map<String, PaperLibrary> parse(List<String> lines) {
        final Map<String, PaperLibrary> libraries = new LinkedHashMap<>();
        final List<String[]> tags = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            final String[] fields = LockedTextFile.decodeLine(line);
            if ("PAPER".equals(fields[0]) && fields.length == 3) {
                libraries.computeIfAbsent(fields[1], user -> new PaperLibrary()).savePaper(fields[2]);
            } else if ("TAG".equals(fields[0]) && fields.length == 4) {
                tags.add(fields);
            }
        }
        // Tags are applied after every paper is loaded, since a tag needs its paper to be saved.
        for (String[] tag : tags) {
            final PaperLibrary library = libraries.get(tag[1]);
            if (library != null && library.containsPaper(tag[2]) && !tag[3].isBlank()) {
                library.addGeneTag(tag[2], tag[3]);
            }
        }
        return libraries;
    }

    private static List<String> format(Map<String, PaperLibrary> libraries) {
        final List<String> lines = new ArrayList<>();
        for (Map.Entry<String, PaperLibrary> entry : libraries.entrySet()) {
            final String userId = entry.getKey();
            final PaperLibrary library = entry.getValue();
            for (String url : library.getSavedUrls()) {
                lines.add(LockedTextFile.encodeLine("PAPER", userId, url));
                for (String geneId : library.getGeneTags(url)) {
                    lines.add(LockedTextFile.encodeLine("TAG", userId, url, geneId));
                }
            }
        }
        return lines;
    }
}