package use_case.upload_pdf;

import entity.PdfFile;
import entity.PdfLibrary;
import use_case.LibraryStorageException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

public class UploadPdfInteractor implements UploadPdfInputBoundary {
    private final UploadPdfDataAccessInterface dataAccess;
    private final UploadPdfOutputBoundary outputBoundary;
    private final String userId;

    public UploadPdfInteractor(UploadPdfDataAccessInterface dataAccess,
                               UploadPdfOutputBoundary outputBoundary,
                               String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute(UploadPdfInputData inputData) {
        String fileName = inputData.getFileName();
        if (fileName == null || fileName.isBlank()) {
            outputBoundary.prepareFailView("No file was selected.");
            return;
        }
        if (!PdfFile.isPdf(fileName)) {
            outputBoundary.prepareFailView("Only PDF files are supported.");
            return;
        }
        if (!PdfFile.isWithinSizeLimit(inputData.getSizeBytes())) {
            outputBoundary.prepareFailView("File must be under 50 MB.");
            return;
        }

        PdfFile pdf = new PdfFile(UUID.randomUUID().toString(), userId, fileName,
                inputData.getSizeBytes(), LocalDateTime.now());
        try {
            dataAccess.storeFile(pdf.getId(), inputData.getSourcePath());
        } catch (IOException e) {
            outputBoundary.prepareFailView("Upload failed. Please try again.");
            return;
        }

        try {
            PdfLibrary library = dataAccess.loadPdfLibrary(userId);
            library.addPdf(pdf);
            dataAccess.savePdfLibrary(userId, library);
        } catch (LibraryStorageException e) {
            // The file was copied but the library couldn't record it, so remove the copy.
            removeStoredCopy(pdf.getId());
            outputBoundary.prepareFailView("Upload failed. Please try again.");
            return;
        }
        outputBoundary.prepareSuccessView();
    }

    private void removeStoredCopy(String pdfId) {
        try {
            dataAccess.deleteFile(pdfId);
        } catch (LibraryStorageException ignored) {
            // The user still sees the upload error; an unused copy does no harm.
        }
    }
}