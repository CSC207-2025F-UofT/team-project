package use_case.open_pdf;

public class OpenPdfOutputData {
    private final String fileName;
    private final String filePath;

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