package app;

import data_access.InMemoryPdfLibraryDataAccess;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperController;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperPresenter;
import interface_adapter.associate_pdf_to_paper.AssociatePdfToPaperViewModel;
import interface_adapter.delete_pdf.DeletePdfController;
import interface_adapter.delete_pdf.DeletePdfPresenter;
import interface_adapter.delete_pdf.DeletePdfViewModel;
import interface_adapter.open_pdf.OpenPdfController;
import interface_adapter.open_pdf.OpenPdfPresenter;
import interface_adapter.open_pdf.OpenPdfViewModel;
import interface_adapter.upload_pdf.UploadPdfController;
import interface_adapter.upload_pdf.UploadPdfPresenter;
import interface_adapter.upload_pdf.UploadPdfViewModel;
import use_case.associate_pdf_to_paper.AssociatePdfToPaperInteractor;
import use_case.delete_pdf.DeletePdfInteractor;
import use_case.open_pdf.OpenPdfInteractor;
import use_case.upload_pdf.UploadPdfInteractor;
import view.AssociatePdfToPaperView;
import view.DeletePdfView;
import view.OpenPdfView;
import view.PdfMenuView;
import view.UploadPdfView;

import java.util.function.Function;

/**
 * Builds the PDF Management screen: one "PDF" dropdown with the upload, attach,
 * open and delete screens, each connected to its use case.
 */
public class PdfManagementBuilder {

    private final InMemoryPdfLibraryDataAccess pdfDataAccess;

    private final String userId;

    private final UploadPdfViewModel uploadPdfViewModel = new UploadPdfViewModel();

    private final AssociatePdfToPaperViewModel associatePdfViewModel = new AssociatePdfToPaperViewModel();

    private final OpenPdfViewModel openPdfViewModel = new OpenPdfViewModel();

    private final DeletePdfViewModel deletePdfViewModel = new DeletePdfViewModel();

    private PdfMenuView view;

    public PdfManagementBuilder(InMemoryPdfLibraryDataAccess pdfDataAccess, String userId) {
        this.pdfDataAccess = pdfDataAccess;
        this.userId = userId;
    }

    public PdfMenuView build() {

        if (view != null) {
            return view;
        }

        // 1. Presenters
        UploadPdfPresenter uploadPresenter = new UploadPdfPresenter(uploadPdfViewModel);
        AssociatePdfToPaperPresenter associatePresenter = new AssociatePdfToPaperPresenter(associatePdfViewModel);
        OpenPdfPresenter openPresenter = new OpenPdfPresenter(openPdfViewModel);
        DeletePdfPresenter deletePresenter = new DeletePdfPresenter(deletePdfViewModel);

        // 2. Interactors
        UploadPdfInteractor uploadInteractor =
                new UploadPdfInteractor(pdfDataAccess, uploadPresenter, userId);
        AssociatePdfToPaperInteractor associateInteractor =
                new AssociatePdfToPaperInteractor(pdfDataAccess, associatePresenter, userId);
        OpenPdfInteractor openInteractor =
                new OpenPdfInteractor(pdfDataAccess, openPresenter, userId);
        DeletePdfInteractor deleteInteractor =
                new DeletePdfInteractor(pdfDataAccess, deletePresenter, userId);

        // 3. Controllers
        OpenPdfController openController = new OpenPdfController(openInteractor);

        // Which paper each PDF is attached to, and the reverse, so the views can show it
        Function<String, String> paperUrlForPdf =
                pdfId -> pdfDataAccess.loadPdfLibrary(userId).getPaperUrlForPdf(pdfId);
        Function<String, String> pdfIdForPaper =
                paperUrl -> pdfDataAccess.loadPdfLibrary(userId).getPdfIdForPaper(paperUrl);

        // 4. Views, each given its controller
        UploadPdfView uploadView = new UploadPdfView(uploadPdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        uploadView.setUploadPdfController(new UploadPdfController(uploadInteractor));
        uploadView.showAttachedPapers(paperUrlForPdf);

        AssociatePdfToPaperView associateView = new AssociatePdfToPaperView(associatePdfViewModel,
                () -> pdfDataAccess.loadLibrary(userId).getSavedUrls(),
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        associateView.setAssociatePdfToPaperController(new AssociatePdfToPaperController(associateInteractor));
        associateView.setOpenPdfController(openController);
        associateView.showAttachments(paperUrlForPdf, pdfIdForPaper);

        OpenPdfView openView = new OpenPdfView(openPdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        openView.setOpenPdfController(openController);
        openView.showAttachedPapers(paperUrlForPdf);

        DeletePdfView deleteView = new DeletePdfView(deletePdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        deleteView.setDeletePdfController(new DeletePdfController(deleteInteractor));
        deleteView.showAttachedPapers(paperUrlForPdf);

        // 5. Shared view: the dropdown holding all four screens
        view = new PdfMenuView();
        view.addScreen(UploadPdfViewModel.VIEW_NAME, uploadView, uploadView::refreshPdfs);
        view.addScreen(AssociatePdfToPaperViewModel.VIEW_NAME, associateView, associateView::refreshLists);
        view.addScreen(OpenPdfViewModel.VIEW_NAME, openView, openView::refreshPdfs);
        view.addScreen(DeletePdfViewModel.VIEW_NAME, deleteView, deleteView::refreshPdfs);

        return view;
    }
}