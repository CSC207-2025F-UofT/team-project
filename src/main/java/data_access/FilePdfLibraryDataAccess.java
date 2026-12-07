package data_access;

import entity.PaperLibrary;
import entity.PdfFile;
import entity.PdfLibrary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import use_case.LibraryStorageException;

/**
 * Keeps PDFs after the app closes.
 *
 * <p>Each uploaded PDF is copied into {@code <directory>/files/<pdf id>.pdf}, so moving or deleting
 * the original file does not matter. Which PDFs each user has, and which saved paper each one is
 * attached to, is kept in {@code <directory>/pdf-library.txt}.
 *
 * <p>Like {@link FilePaperLibraryDataAccess}: {@code loadPdfLibrary} returns a new copy read from
 * disk, {@code savePdfLibrary} applies only what the caller changed (PDFs added or removed, PDFs
 * attached) to what is on disk right now, and a failed write leaves the file as it was.
 *
 * <p>Each line of pdf-library.txt is one record, with tab-separated, URL-encoded fields:
 * <pre>
 * PDF   userId  pdfId  fileName  sizeBytes  uploadedAt
 * LINK  userId  paperUrl  pdfId
 * </pre>
 */
public class FilePdfLibraryDataAccess implements PdfLibraryDataAccess {
    static final String LIBRARY_FILE = "pdf-library.txt";
    private static final String FILES_FOLDER = "files";

    private final InMemoryPaperLibraryDataAccess paperLibraryDataAccess;
    private final LockedTextFile libraryFile;
    private final Path filesFolder;
    // For each library handed out by loadPdfLibrary: what it looked like then (or when last saved).
    private final Map<PdfLibrary, PdfLibrary> handedOut = new WeakHashMap<>();

    /**
     * @param directory              where to keep the PDFs, e.g. data/pdfs (created if missing)
     * @param paperLibraryDataAccess the saved papers, so PDFs can be attached to them
     * @throws LibraryStorageException naming the folder, if it can't be used
     */
    public FilePdfLibraryDataAccess(Path directory, InMemoryPaperLibraryDataAccess paperLibraryDataAccess) {
        this(LockedTextFile.prepareFolder(directory, "PDF"), paperLibraryDataAccess,
                new LockedTextFile(directory.resolve(LIBRARY_FILE)));
    }

    /** Lets tests give a file that fails on purpose. */
    FilePdfLibraryDataAccess(Path directory, InMemoryPaperLibraryDataAccess paperLibraryDataAccess,
                             LockedTextFile libraryFile) {
        this.paperLibraryDataAccess = paperLibraryDataAccess;
        this.libraryFile = libraryFile;
        this.filesFolder = LockedTextFile.prepareFolder(directory.resolve(FILES_FOLDER), "stored PDF files");
        readAll(); // Fails now, at startup, if the file can't be read.
    }

    @Override
    public PaperLibrary loadLibrary(String userId) {
        return paperLibraryDataAccess.loadLibrary(userId);
    }

    @Override
    public synchronized PdfLibrary loadPdfLibrary(String userId) {
        final PdfLibrary library = readAll().getOrDefault(userId, new PdfLibrary());
        handedOut.put(library, copyOf(library));
        return library;
    }

    @Override
    public synchronized void savePdfLibrary(String userId, PdfLibrary library) {
        // A library that didn't come from loadPdfLibrary counts as edits to an empty library.
        final PdfLibrary before = handedOut.getOrDefault(library, new PdfLibrary());
        try {
            libraryFile.update(lines -> {
                final Map<String, PdfLibrary> all = parse(lines);
                applyChanges(before, library, all.computeIfAbsent(userId, id -> new PdfLibrary()));
                return format(all);
            });
        } catch (IOException e) {
            throw new LibraryStorageException("Could not save your PDF list to:\n" + libraryFile.getPath(), e);
        }
        handedOut.put(library, copyOf(library));
    }

    /** Copies the uploaded file into the app's own folder. */
    @Override
    public void storeFile(String pdfId, String sourcePath) throws IOException {
        Files.copy(Path.of(sourcePath), storedFile(pdfId), StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public String getFilePath(String pdfId) {
        final Path file = storedFile(pdfId);
        return Files.exists(file) ? file.toString() : null;
    }

    @Override
    public void deleteFile(String pdfId) {
        try {
            Files.deleteIfExists(storedFile(pdfId));
        } catch (IOException e) {
            throw new LibraryStorageException("Could not delete the stored PDF:\n" + storedFile(pdfId), e);
        }
    }

    private Path storedFile(String pdfId) {
        return filesFolder.resolve(pdfId + ".pdf");
    }

    /** Applies what changed from {@code before} to {@code after} onto {@code onDisk}. */
    private static void applyChanges(PdfLibrary before, PdfLibrary after, PdfLibrary onDisk) {
        for (PdfFile pdf : before.getPdfs()) {
            if (!after.containsPdf(pdf.getId())) {
                onDisk.removePdf(pdf.getId()); // also detaches it
            }
        }
        for (PdfFile pdf : after.getPdfs()) {
            if (!before.containsPdf(pdf.getId())) {
                onDisk.addPdf(pdf);
            }
        }
        for (PdfFile pdf : after.getPdfs()) {
            final String paperUrl = after.getPaperUrlForPdf(pdf.getId());
            if (paperUrl != null && !paperUrl.equals(before.getPaperUrlForPdf(pdf.getId()))) {
                // Does nothing if another copy of the app deleted this PDF since.
                onDisk.attachToPaper(paperUrl, pdf.getId());
            }
        }
    }

    private static PdfLibrary copyOf(PdfLibrary library) {
        final PdfLibrary copy = new PdfLibrary();
        for (PdfFile pdf : library.getPdfs()) {
            copy.addPdf(pdf);
        }
        for (PdfFile pdf : library.getPdfs()) {
            final String paperUrl = library.getPaperUrlForPdf(pdf.getId());
            if (paperUrl != null) {
                copy.attachToPaper(paperUrl, pdf.getId());
            }
        }
        return copy;
    }

    // ---------- reading and writing pdf-library.txt ----------

    private Map<String, PdfLibrary> readAll() {
        try {
            return parse(libraryFile.read());
        } catch (IOException e) {
            throw new LibraryStorageException("Could not read your PDF list from:\n" + libraryFile.getPath(), e);
        }
    }

    private static Map<String, PdfLibrary> parse(List<String> lines) {
        final Map<String, PdfLibrary> libraries = new LinkedHashMap<>();
        final List<String[]> links = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            final String[] fields = LockedTextFile.decodeLine(line);
            if ("PDF".equals(fields[0]) && fields.length == 6) {
                try {
                    final String userId = fields[1];
                    final PdfFile pdf = new PdfFile(fields[2], userId, fields[3],
                            Long.parseLong(fields[4]), LocalDateTime.parse(fields[5]));
                    libraries.computeIfAbsent(userId, id -> new PdfLibrary()).addPdf(pdf);
                } catch (RuntimeException badLine) {
                    // A damaged line is skipped, so one bad record can't stop the app from starting.
                }
            } else if ("LINK".equals(fields[0]) && fields.length == 4) {
                links.add(fields);
            }
        }
        // Links are applied after every PDF is loaded, since a link needs its PDF to exist.
        for (String[] link : links) {
            final PdfLibrary library = libraries.get(link[1]);
            if (library != null) {
                library.attachToPaper(link[2], link[3]);
            }
        }
        return libraries;
    }

    private static List<String> format(Map<String, PdfLibrary> libraries) {
        final List<String> lines = new ArrayList<>();
        for (Map.Entry<String, PdfLibrary> entry : libraries.entrySet()) {
            final String userId = entry.getKey();
            for (PdfFile pdf : entry.getValue().getPdfs()) {
                lines.add(LockedTextFile.encodeLine("PDF", userId, pdf.getId(), pdf.getFileName(),
                        String.valueOf(pdf.getSizeBytes()), pdf.getUploadedAt().toString()));
                final String paperUrl = entry.getValue().getPaperUrlForPdf(pdf.getId());
                if (paperUrl != null) {
                    lines.add(LockedTextFile.encodeLine("LINK", userId, paperUrl, pdf.getId()));
                }
            }
        }
        return lines;
    }
}