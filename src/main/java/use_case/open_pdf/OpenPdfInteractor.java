package use_case.open_pdf;

import entity.PdfFile;

/**
 * INTERACTOR for use case 4.3 OpenPdf.
 */
public class OpenPdfInteractor implements OpenPdfInputBoundary {

    private final OpenPdfDataAccessInterface pdfDataAccessObject;
    private final OpenPdfOutputBoundary presenter;

    public OpenPdfInteractor(OpenPdfDataAccessInterface pdfDataAccessObject,
                             OpenPdfOutputBoundary presenter) {
        this.pdfDataAccessObject = pdfDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(OpenPdfInputData inputData) {

        PdfFile pdf = pdfDataAccessObject.getPdf(inputData.getPdfId());
        if (pdf == null) {
            presenter.prepareFailView("PDF not found.");
            return;
        }

        // Step 3: check the PDF belongs to the user.
        if (!pdf.belongsTo(inputData.getUserId())) {
            presenter.prepareFailView("You can only open your own PDFs.");
            return;
        }

        // Alternative flow 4a: the file can't be loaded.
        String filePath = pdfDataAccessObject.getFilePath(pdf.getId());
        if (filePath == null) {
            presenter.prepareFailView("The file could not be loaded.");
            return;
        }

        // Step 4: hand the file to the presenter so the view can open it.
        presenter.prepareSuccessView(new OpenPdfOutputData(pdf.getFileName(), filePath));
    }
}
