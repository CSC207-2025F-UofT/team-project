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
import view.PdfMenuView;

import java.nio.file.Path;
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

    private final InMemoryPdfLibraryDataAccess pdfDataAccess = new InMemoryPdfLibraryDataAccess(dataAccess);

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

    /** Adds PDF Management as one tab with its own dropdown (built by PdfManagementBuilder). */
    public AppBuilder addPdfManagementView() {
        final PdfMenuView pdfView = new PdfManagementBuilder(pdfDataAccess, userId).build();
        views.addTab(PdfMenuView.VIEW_NAME, pdfView);
        views.addChangeListener(event -> pdfView.refreshCurrentScreen());
        return this;
    }

    /** Adds paper search (arXiv + PubMed) as a tab. */
    public AppBuilder addSearchPaperView() {
        views.addTab("search paper", SearchPaperApp.createSearchPaperUseCaseView());
        return this;
    }

    /** Adds gene management ("Manage genes" + "Gene graph") as a tab. */
    public AppBuilder addGeneManagementView() {
        final Path dataDirectory = Path.of(System.getProperty("user.home"), ".csc207-gene-demo");
        views.addTab("genes", GeneWorkspace.forDemo(dataDirectory));
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Personal Paper Library");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(views);
        return application;
    }
}
