package app;

import data_access.InMemoryPaperLibraryDataAccess;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.save_paper.SavePaperInteractor;
import view.RemovePaperView;
import view.SavePaperView;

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
import view.UploadPdfView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/** Assembles the views and use cases using one personal library. */
public class AppBuilder {
    private final InMemoryPaperLibraryDataAccess dataAccess = new InMemoryPaperLibraryDataAccess();
    private final String userId;
    private final JTabbedPane views = new JTabbedPane();
    private final SavePaperViewModel saveViewModel = new SavePaperViewModel();
    private final RemovePaperViewModel removeViewModel = new RemovePaperViewModel();
    private SavePaperView saveView;
    private RemovePaperView removeView;

    /*PDF Management private variables
     */
    private final InMemoryPdfLibraryDataAccess pdfDataAccess = new InMemoryPdfLibraryDataAccess(dataAccess);
    private final UploadPdfViewModel uploadPdfViewModel = new UploadPdfViewModel();
    private final AssociatePdfToPaperViewModel associatePdfViewModel = new AssociatePdfToPaperViewModel();
    private final OpenPdfViewModel openPdfViewModel = new OpenPdfViewModel();
    private final DeletePdfViewModel deletePdfViewModel = new DeletePdfViewModel();
    private UploadPdfView uploadPdfView;
    private AssociatePdfToPaperView associatePdfView;
    private OpenPdfView openPdfView;
    private DeletePdfView deletePdfView;

    public AppBuilder(String userId) {
        this.userId = userId;
    }

    public AppBuilder addSavePaperView() {
        saveView = new SavePaperView(saveViewModel);
        views.addTab(SavePaperViewModel.VIEW_NAME, saveView);
        return this;
    }

    public AppBuilder addRemovePaperView() {
        removeView = new RemovePaperView(removeViewModel,
                () -> dataAccess.loadLibrary(userId).getSavedUrls());
        views.addTab(RemovePaperViewModel.VIEW_NAME, removeView);
        views.addChangeListener(event -> removeView.refreshPapers());
        return this;
    }

    public AppBuilder addSavePaperUseCase() {
        final SavePaperPresenter presenter = new SavePaperPresenter(saveViewModel);
        final SavePaperInteractor interactor = new SavePaperInteractor(dataAccess, presenter, userId);
        saveView.setSavePaperController(new SavePaperController(interactor));
        return this;
    }

    public AppBuilder addRemovePaperUseCase() {
        final RemovePaperPresenter presenter = new RemovePaperPresenter(removeViewModel);
        final RemovePaperInteractor interactor = new RemovePaperInteractor(dataAccess, presenter, userId);
        removeView.setRemovePaperController(new RemovePaperController(interactor));
        return this;
    }

    /** Supplies user story 1 results; use the Swing event thread for later updates. */
    public AppBuilder setSearchResults(java.util.List<entity.Paper> papers) {
        saveViewModel.setSearchResults(papers);
        return this;
    }

    public AppBuilder addUploadPdfView() {
        uploadPdfView = new UploadPdfView(uploadPdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        views.addTab(UploadPdfViewModel.VIEW_NAME, uploadPdfView);
        views.addChangeListener(event -> uploadPdfView.refreshPdfs());
        return this;
    }

    public AppBuilder addAssociatePdfToPaperView() {
        associatePdfView = new AssociatePdfToPaperView(associatePdfViewModel,
                () -> dataAccess.loadLibrary(userId).getSavedUrls(),
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        views.addTab(AssociatePdfToPaperViewModel.VIEW_NAME, associatePdfView);
        views.addChangeListener(event -> associatePdfView.refreshLists());
        return this;
    }

    public AppBuilder addOpenPdfView() {
        openPdfView = new OpenPdfView(openPdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        views.addTab(OpenPdfViewModel.VIEW_NAME, openPdfView);
        views.addChangeListener(event -> openPdfView.refreshPdfs());
        return this;
    }

    public AppBuilder addDeletePdfView() {
        deletePdfView = new DeletePdfView(deletePdfViewModel,
                () -> pdfDataAccess.loadPdfLibrary(userId).getPdfs());
        views.addTab(DeletePdfViewModel.VIEW_NAME, deletePdfView);
        views.addChangeListener(event -> deletePdfView.refreshPdfs());
        return this;
    }

    public AppBuilder addUploadPdfUseCase() {
        final UploadPdfPresenter presenter = new UploadPdfPresenter(uploadPdfViewModel);
        final UploadPdfInteractor interactor = new UploadPdfInteractor(pdfDataAccess, presenter, userId);
        uploadPdfView.setUploadPdfController(new UploadPdfController(interactor));
        return this;
    }

    public AppBuilder addAssociatePdfToPaperUseCase() {
        final AssociatePdfToPaperPresenter presenter = new AssociatePdfToPaperPresenter(associatePdfViewModel);
        final AssociatePdfToPaperInteractor interactor =
                new AssociatePdfToPaperInteractor(pdfDataAccess, presenter, userId);
        associatePdfView.setAssociatePdfToPaperController(new AssociatePdfToPaperController(interactor));
        return this;
    }

    public AppBuilder addOpenPdfUseCase() {
        final OpenPdfPresenter presenter = new OpenPdfPresenter(openPdfViewModel);
        final OpenPdfInteractor interactor = new OpenPdfInteractor(pdfDataAccess, presenter, userId);
        openPdfView.setOpenPdfController(new OpenPdfController(interactor));
        return this;
    }

    public AppBuilder addDeletePdfUseCase() {
        final DeletePdfPresenter presenter = new DeletePdfPresenter(deletePdfViewModel);
        final DeletePdfInteractor interactor = new DeletePdfInteractor(pdfDataAccess, presenter, userId);
        deletePdfView.setDeletePdfController(new DeletePdfController(interactor));
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Personal Paper Library");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(views);
        return application;
    }
}
