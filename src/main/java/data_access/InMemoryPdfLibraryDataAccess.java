package data_access;

import entity.PaperLibrary;
import entity.PdfLibrary;
import java.util.HashMap;
import java.util.Map;

/**
 * Keeps each user's PDF library in memory. Files are not copied: it remembers where
 * each uploaded file is on disk. Reads saved papers from the shared paper library.
 */
public class InMemoryPdfLibraryDataAccess implements PdfLibraryDataAccess {
    private final InMemoryPaperLibraryDataAccess paperLibraryDataAccess;
    private final Map<String, PdfLibrary> libraries = new HashMap<>();
    private final Map<String, String> filePaths = new HashMap<>();

    public InMemoryPdfLibraryDataAccess(InMemoryPaperLibraryDataAccess paperLibraryDataAccess) {
        this.paperLibraryDataAccess = paperLibraryDataAccess;
    }

    @Override
    public PaperLibrary loadLibrary(String userId) {
        return paperLibraryDataAccess.loadLibrary(userId);
    }

    @Override
    public PdfLibrary loadPdfLibrary(String userId) {
        PdfLibrary library = libraries.get(userId);
        if (library == null) {
            return new PdfLibrary();
        }
        return library;
    }

    @Override
    public void savePdfLibrary(String userId, PdfLibrary library) {
        libraries.put(userId, library);
    }

    @Override
    public void storeFile(String pdfId, String sourcePath) {
        filePaths.put(pdfId, sourcePath);
    }

    @Override
    public String getFilePath(String pdfId) {
        return filePaths.get(pdfId);
    }

    @Override
    public void deleteFile(String pdfId) {
        filePaths.remove(pdfId);
    }
}