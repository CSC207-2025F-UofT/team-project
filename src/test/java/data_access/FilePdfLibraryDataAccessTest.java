package data_access;

import entity.PaperLibrary;
import entity.PdfFile;
import entity.PdfLibrary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.LibraryStorageException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePdfLibraryDataAccessTest {
    private static final String PAPER_A = "https://pubmed.ncbi.nlm.nih.gov/1/";
    private static final String PAPER_B = "https://arxiv.org/abs/2/";

    @Test
    void pdfBytesDetailsAndAttachmentComeBackAfterRestart(@TempDir Path directory) throws IOException {
        Path upload = Files.write(directory.resolve("my paper (final) #2 & 50%.pdf"), new byte[] {37, 80, 68, 70});
        FilePdfLibraryDataAccess store = open(directory);
        upload(store, "Tony", "pdf-1", upload, PAPER_A);
        Files.delete(upload); // the app keeps its own copy

        FilePdfLibraryDataAccess reopened = open(directory);
        PdfLibrary library = reopened.loadPdfLibrary("Tony");
        PdfFile pdf = library.getPdf("pdf-1");
        assertEquals("my paper (final) #2 & 50%.pdf", pdf.getFileName());
        assertEquals(4, pdf.getSizeBytes());
        assertEquals("pdf-1", library.getPdfIdForPaper(PAPER_A));
        assertArrayEquals(new byte[] {37, 80, 68, 70}, Files.readAllBytes(Path.of(reopened.getFilePath("pdf-1"))));
    }

    @Test
    void twoOpenCopiesOfTheAppKeepEachOthersAccounts(@TempDir Path directory) throws IOException {
        Path upload = Files.write(directory.resolve("notes.pdf"), new byte[] {1});
        FilePdfLibraryDataAccess first = open(directory);
        FilePdfLibraryDataAccess second = open(directory);

        upload(first, "Alice", "alice-pdf", upload, PAPER_A);
        upload(second, "Bob", "bob-pdf", upload, PAPER_B);

        FilePdfLibraryDataAccess restarted = open(directory);
        assertEquals("alice-pdf", restarted.loadPdfLibrary("Alice").getPdfIdForPaper(PAPER_A));
        assertEquals("bob-pdf", restarted.loadPdfLibrary("Bob").getPdfIdForPaper(PAPER_B));
    }

    @Test
    void twoOpenCopiesEditingTheSameAccountKeepBothChanges(@TempDir Path directory) throws IOException {
        Path upload = Files.write(directory.resolve("notes.pdf"), new byte[] {1});
        upload(open(directory), "Alice", "old-pdf", upload, null);
        FilePdfLibraryDataAccess first = open(directory);
        FilePdfLibraryDataAccess second = open(directory);
        PdfLibrary inSecond = second.loadPdfLibrary("Alice");

        upload(first, "Alice", "new-pdf", upload, PAPER_A);
        inSecond.removePdf("old-pdf"); // this copy never saw new-pdf
        second.savePdfLibrary("Alice", inSecond);

        PdfLibrary result = open(directory).loadPdfLibrary("Alice");
        assertEquals(List.of("new-pdf"), ids(result));
        assertEquals("new-pdf", result.getPdfIdForPaper(PAPER_A));
    }

    @Test
    void aFailedSaveKeepsTheLastSavedStateAndCanBeRetried(@TempDir Path directory) throws IOException {
        Path upload = Files.write(directory.resolve("notes.pdf"), new byte[] {1});
        FilePaperLibraryDataAccessTest.FailingFile file =
                new FilePaperLibraryDataAccessTest.FailingFile(directory.resolve(FilePdfLibraryDataAccess.LIBRARY_FILE));
        FilePdfLibraryDataAccess store = new FilePdfLibraryDataAccess(directory, papers(directory), file);
        upload(store, "Alice", "pdf-1", upload, null);

        file.failuresLeft = 1;
        PdfLibrary library = store.loadPdfLibrary("Alice");
        library.attachToPaper(PAPER_A, "pdf-1");
        assertThrows(LibraryStorageException.class, () -> store.savePdfLibrary("Alice", library));
        assertNull(store.loadPdfLibrary("Alice").getPdfIdForPaper(PAPER_A));

        PdfLibrary retry = store.loadPdfLibrary("Alice");
        assertTrue(retry.attachToPaper(PAPER_A, "pdf-1"));
        store.savePdfLibrary("Alice", retry);
        assertEquals("pdf-1", open(directory).loadPdfLibrary("Alice").getPdfIdForPaper(PAPER_A));
    }

    @Test
    void anUnusableFolderIsReportedByName(@TempDir Path directory) throws IOException {
        Path notAFolder = Files.createFile(directory.resolve("pdfs"));

        LibraryStorageException error = assertThrows(LibraryStorageException.class,
                () -> new FilePdfLibraryDataAccess(notAFolder, new InMemoryPaperLibraryDataAccess()));
        assertTrue(error.getMessage().contains(notAFolder.toAbsolutePath().toString()), error.getMessage());
    }

    private static FilePdfLibraryDataAccess open(Path directory) {
        return new FilePdfLibraryDataAccess(directory, papers(directory));
    }

    private static InMemoryPaperLibraryDataAccess papers(Path directory) {
        FilePaperLibraryDataAccess papers = new FilePaperLibraryDataAccess(directory.resolve("papers"));
        for (String user : List.of("Alice", "Bob", "Tony")) {
            PaperLibrary library = papers.loadLibrary(user);
            library.savePaper(PAPER_A);
            library.savePaper(PAPER_B);
            papers.saveLibrary(user, library);
        }
        return papers;
    }

    private static void upload(FilePdfLibraryDataAccess store, String user, String pdfId, Path file,
                               String paperUrl) throws IOException {
        store.storeFile(pdfId, file.toString());
        PdfLibrary library = store.loadPdfLibrary(user);
        library.addPdf(new PdfFile(pdfId, user, file.getFileName().toString(), Files.size(file),
                LocalDateTime.of(2026, 12, 1, 12, 0)));
        if (paperUrl != null) {
            library.attachToPaper(paperUrl, pdfId);
        }
        store.savePdfLibrary(user, library);
    }

    private static List<String> ids(PdfLibrary library) {
        return library.getPdfs().stream().map(PdfFile::getId).collect(java.util.stream.Collectors.toList());
    }
}