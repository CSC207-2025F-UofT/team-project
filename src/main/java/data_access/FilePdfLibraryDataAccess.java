package data_access;

import entity.PaperLibrary;
import entity.PdfFile;
import entity.PdfLibrary;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps PDFs after the app closes.
 *
 * <p>Each uploaded PDF is copied into {@code <directory>/files/<pdf id>.pdf}, so moving or deleting
 * the original file does not matter. Which PDFs each user has, and which saved paper each one is
 * attached to, is written to {@code <directory>/pdf-library.txt} every time it changes.
 *
 * <p>Each line of that file is one record, with tab-separated, URL-encoded fields:
 * <pre>
 * PDF   userId  pdfId  fileName  sizeBytes  uploadedAt
 * LINK  userId  paperUrl  pdfId
 * </pre>
 */
public class FilePdfLibraryDataAccess implements PdfLibraryDataAccess {
    private static final String LIBRARY_FILE = "pdf-library.txt";
    private static final String FILES_FOLDER = "files";

    private final InMemoryPaperLibraryDataAccess paperLibraryDataAccess;
    private final Path libraryFile;
    private final Path filesFolder;
    private final Map<String, PdfLibrary> libraries = new HashMap<>();

    /**
     * @param directory              where to keep the PDFs, e.g. data/pdfs (created if missing)
     * @param paperLibraryDataAccess the saved papers, so PDFs can be attached to them
     */
    public FilePdfLibraryDataAccess(Path directory, InMemoryPaperLibraryDataAccess paperLibraryDataAccess) {
        this.paperLibraryDataAccess = paperLibraryDataAccess;
        this.libraryFile = directory.resolve(LIBRARY_FILE);
        this.filesFolder = directory.resolve(FILES_FOLDER);
        try {
            Files.createDirectories(filesFolder);
            readLibraryFile();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not open the PDF library in " + directory, e);
        }
    }

    @Override
    public PaperLibrary loadLibrary(String userId) {
        return paperLibraryDataAccess.loadLibrary(userId);
    }

    @Override
    public PdfLibrary loadPdfLibrary(String userId) {
        return libraries.computeIfAbsent(userId, id -> new PdfLibrary());
    }

    @Override
    public void savePdfLibrary(String userId, PdfLibrary library) {
        libraries.put(userId, library);
        writeLibraryFile();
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
            throw new UncheckedIOException("Could not delete the stored PDF " + pdfId, e);
        }
    }

    private Path storedFile(String pdfId) {
        return filesFolder.resolve(pdfId + ".pdf");
    }

    // ---------- reading and writing pdf-library.txt ----------

    private void readLibraryFile() throws IOException {
        if (!Files.exists(libraryFile)) {
            return;
        }
        final List<String[]> links = new ArrayList<>();
        for (String line : Files.readAllLines(libraryFile, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            final String[] fields = decode(line.split("\t", -1));
            if ("PDF".equals(fields[0]) && fields.length == 6) {
                try {
                    final String userId = fields[1];
                    loadPdfLibrary(userId).addPdf(new PdfFile(fields[2], userId, fields[3],
                            Long.parseLong(fields[4]), LocalDateTime.parse(fields[5])));
                } catch (RuntimeException badLine) {
                    // A damaged line is skipped, so one bad record can't stop the app from starting.
                }
            } else if ("LINK".equals(fields[0]) && fields.length == 4) {
                links.add(fields);
            }
        }
        // Links are applied after every PDF is loaded, since a link needs its PDF to exist.
        for (String[] link : links) {
            loadPdfLibrary(link[1]).attachToPaper(link[2], link[3]);
        }
    }

    private void writeLibraryFile() {
        final List<String> lines = new ArrayList<>();
        for (Map.Entry<String, PdfLibrary> entry : libraries.entrySet()) {
            final String userId = entry.getKey();
            for (PdfFile pdf : entry.getValue().getPdfs()) {
                lines.add(encode("PDF", userId, pdf.getId(), pdf.getFileName(),
                        String.valueOf(pdf.getSizeBytes()), pdf.getUploadedAt().toString()));
                final String paperUrl = entry.getValue().getPaperUrlForPdf(pdf.getId());
                if (paperUrl != null) {
                    lines.add(encode("LINK", userId, paperUrl, pdf.getId()));
                }
            }
        }
        try {
            // Write to a temporary file first, so a crash mid-write can't leave a half-written library.
            final Path temporary = libraryFile.resolveSibling(LIBRARY_FILE + ".tmp");
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            Files.move(temporary, libraryFile, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the PDF library", e);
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