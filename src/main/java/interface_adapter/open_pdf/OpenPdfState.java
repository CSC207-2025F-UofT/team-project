package interface_adapter.open_pdf;

/**
 * The state for the OpenPdf View Model.
 */
public class OpenPdfState {
    private String message = "";

    private String fileName = "";
    private String filePath = "";

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Empty unless the last open succeeded.
     */
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}