package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import entity.PaperLibrary;
import entity.PdfFile;
import entity.PdfLibrary;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.UploadPdfView;
import view.ViewSavedPapersView;

import static app.SwingTestComponents.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AccountPdfLibraryTest {
    private static final String PAPER = "https://example.org/shared-paper";

    @Test
    void pdfToolsAndMyLibraryShowOnlyTheOwnersAttachmentAfterSwitchingAccounts(
            @TempDir Path directory) throws Exception {
        InMemoryPaperLibraryDataAccess papers = new InMemoryPaperLibraryDataAccess();
        for (String user : List.of("Alice", "Bob")) {
            PaperLibrary library = new PaperLibrary();
            library.savePaper(PAPER);
            papers.saveLibrary(user, library);
        }
        InMemoryPdfLibraryDataAccess pdfs = new InMemoryPdfLibraryDataAccess(papers);
        PdfLibrary alicePdfs = new PdfLibrary();
        PdfFile attachment = new PdfFile("alice-pdf", "Alice", "notes.pdf", 128,
                LocalDateTime.of(2026, 1, 1, 0, 0));
        alicePdfs.addPdf(attachment);
        alicePdfs.attachToPaper(PAPER, attachment.getId());
        pdfs.savePdfLibrary("Alice", alicePdfs);

        SwingUtilities.invokeAndWait(() -> {
            SignedInWorkspace workspace = TeamIntegrationMain.createWorkspace(directory, papers, pdfs);
            assertAttachment(workspace, "Alice", attachment);
            assertAttachment(workspace, "Bob", null);
            assertAttachment(workspace, "Alice", attachment);
        });
    }

    private static void assertAttachment(SignedInWorkspace workspace, String user, PdfFile expected) {
        workspace.sessionChanged(user);
        UploadPdfView uploads = find(workspace, UploadPdfView.class, view -> true);
        assertNotNull(uploads);
        JList<?> uploadedFiles = find(uploads, JList.class, list -> true);
        assertEquals(expected == null ? 0 : 1, uploadedFiles.getModel().getSize());
        if (expected != null) {
            assertEquals(expected.getId(), ((PdfFile) uploadedFiles.getModel().getElementAt(0)).getId());
        }

        ViewSavedPapersView library = find(workspace, ViewSavedPapersView.class, view -> true);
        assertNotNull(library);
        JList<?> savedPapers = find(library, JList.class, list -> true);
        assertEquals(PAPER, savedPapers.getModel().getElementAt(0));
        savedPapers.setSelectedIndex(0);
        JButton open = find(library, JButton.class, button -> "Open PDF".equals(button.getText()));
        assertNotNull(open);
        assertEquals(expected != null, open.isEnabled());
        workspace.sessionChanged(null);
    }
}
