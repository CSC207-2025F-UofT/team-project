package use_case.open_pdf;

/**
 * The data the use case sends OUT so the view can open the file.
 * Actually opening it (for example with java.awt.Desktop) is the view's job,
 * because that is a UI detail.
 */
public class OpenPdfOutputData {
    private final String fileName; // e.g. for the window title
    private final String filePath; // where the stored file is

    public OpenPdfOutputData(String fileName, String filePath) {
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }
}
