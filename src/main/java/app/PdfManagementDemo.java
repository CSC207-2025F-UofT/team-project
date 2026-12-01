package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import entity.PaperLibrary;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Opens PDF Management on its own, with a few papers already saved,
 * so the upload, attach, open and delete screens can be tried right away.
 */
public class PdfManagementDemo {

    private static final String USER_ID = "demo-user";

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // 1. A paper library with some saved papers
            InMemoryPaperLibraryDataAccess paperDataAccess = new InMemoryPaperLibraryDataAccess();
            PaperLibrary library = paperDataAccess.loadLibrary(USER_ID);
            library.savePaper("https://arxiv.org/abs/1706.03762");
            library.savePaper("https://pubmed.ncbi.nlm.nih.gov/23287718/");
            library.savePaper("https://www.nature.com/articles/s41586-021-03819-2");
            paperDataAccess.saveLibrary(USER_ID, library);

            // 2. PDF storage that reads those saved papers
            InMemoryPdfLibraryDataAccess pdfDataAccess = new InMemoryPdfLibraryDataAccess(paperDataAccess);

            // 3. The PDF Management screen
            JFrame frame = new JFrame("PDF Management");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new PdfManagementBuilder(pdfDataAccess, USER_ID).build());
            frame.setSize(800, 450);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}