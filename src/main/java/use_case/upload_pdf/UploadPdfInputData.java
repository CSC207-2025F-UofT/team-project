package use_case.upload_pdf;

public class UploadPdfInputData {
    private final String fileName;
    private final long sizeBytes;
    private final String sourcePath;

    public UploadPdfInputData(String fileName, long sizeBytes, String sourcePath) {
        this.fileName = fileName;
        this.sizeBytes = sizeBytes;
        this.sourcePath = sourcePath;
    }

    public String getFileName() {
        return this.fileName;
    }

    public long getSizeBytes() {
        return this.sizeBytes;
    }

    public String getSourcePath() {
        return this.sourcePath;
    }
}