package use_case.delete_pdf;

import entity.Paper;
import entity.PdfFile;

/**
 * INTERACTOR for use case 4.4 DeletePdf.
 */
public class DeletePdfInteractor implements DeletePdfInputBoundary {

    private final DeletePdfDataAccessInterface dataAccessObject;
    private final DeletePdfOutputBoundary presenter;

    public DeletePdfInteractor(DeletePdfDataAccessInterface dataAccessObject,
                               DeletePdfOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeletePdfInputData inputData) {

        PdfFile pdf = dataAccessObject.getPdf(inputData.getPdfId());
        if (pdf == null || !pdf.belongsTo(inputData.getUserId())) {
            presenter.prepareFailView("PDF not found.");
            return;
        }

        // Step 5, part 1: remove the link from the paper, if there is one.
        // The paper itself stays in the library (step 6).
        String detachedPaperTitle = null;
        Paper paper = dataAccessObject.findPaperByPdfId(pdf.getId());
        if (paper != null) {
            paper.detachPdf();
            dataAccessObject.savePaper(paper);
            detachedPaperTitle = paper.getTitle();
        }

        // Step 5, part 2: delete the file.
        dataAccessObject.deletePdf(pdf.getId());

        // Step 6: success.
        presenter.prepareSuccessView(
                new DeletePdfOutputData(pdf.getId(), pdf.getFileName(), detachedPaperTitle));
    }
}
