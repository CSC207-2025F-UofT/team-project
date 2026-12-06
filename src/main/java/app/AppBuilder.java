package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.InMemoryPdfLibraryDataAccess;
import entity.PdfLibrary;
import interface_adapter.open_pdf.OpenPdfController;
import interface_adapter.open_pdf.OpenPdfPresenter;
import interface_adapter.open_pdf.OpenPdfViewModel;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperPresenter;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersPresenter;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import java.awt.event.HierarchyEvent;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import use_case.gene.GeneDataAccessInterface;
import use_case.open_pdf.OpenPdfInteractor;
import use_case.organize_paper.OrganizePaperInputBoundary;
import use_case.organize_paper.OrganizePaperInputData;
import use_case.organize_paper.OrganizePaperInteractor;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.save_paper.SavePaperInteractor;
import use_case.view_saved_papers.ViewSavedPapersInteractor;
import view.FontScaleManager;
import view.OrganizePaperView;
import view.PdfMenuView;
import view.RemovePaperView;
import view.SavePaperView;
import view.ViewSavedPapersView;

/**
 * Assembles the views and use cases using one personal library.
 */
public class AppBuilder {
    private final InMemoryPaperLibraryDataAccess dataAccess;
    private final InMemoryPdfLibraryDataAccess pdfDataAccess;
    private final Supplier<GeneDataAccessInterface> currentGenes;
    private final String userId;
    private final JTabbedPane views = new JTabbedPane();
    private final SavePaperViewModel saveViewModel = new SavePaperViewModel();
    private final RemovePaperViewModel removeViewModel = new RemovePaperViewModel();
    private final OrganizePaperViewModel organizeViewModel = new OrganizePaperViewModel();
    private OrganizePaperView organizeView;
    private final ViewSavedPapersViewModel viewSavedPapersViewModel = new ViewSavedPapersViewModel();
    private ViewSavedPapersView viewSavedPapersView;
    private GeneWorkspace geneWorkspace;
    private SavePaperView saveView;
    private RemovePaperView removeView;

    public AppBuilder(String userId) {
        this(userId, null);
    }

    public AppBuilder(String userId, GeneDataAccessInterface genes) {
        this(userId, genes, new InMemoryPaperLibraryDataAccess());
    }

    AppBuilder(String userId, GeneDataAccessInterface genes, InMemoryPaperLibraryDataAccess papers) {
        this(userId, papers, new InMemoryPdfLibraryDataAccess(papers), genes == null ? null : () -> genes);
    }

    AppBuilder(String userId, InMemoryPaperLibraryDataAccess papers, InMemoryPdfLibraryDataAccess pdfs,
               Supplier<GeneDataAccessInterface> currentGenes) {
        this.userId = userId;
        this.dataAccess = papers;
        this.pdfDataAccess = pdfs;
        this.currentGenes = currentGenes == null ? () -> geneWorkspace().getGeneDataAccess() : currentGenes;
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

    /**
     * Supplies user story 1 results; use the Swing event thread for later updates.
     */
    public AppBuilder setSearchResults(java.util.List<entity.Paper> papers) {
        saveViewModel.setSearchResults(papers);
        return this;
    }

    /**
     * Adds PDF Management as one tab with its own dropdown (built by PdfManagementBuilder).
     */
    public AppBuilder addPdfManagementView() {
        final PdfMenuView pdfView = new PdfManagementBuilder(pdfDataAccess, userId).build();
        views.addTab(PdfMenuView.VIEW_NAME, pdfView);
        views.addChangeListener(event -> pdfView.refreshCurrentScreen());
        return this;
    }

    /**
     * Adds paper search (arXiv + PubMed) as a tab.
     */
    public AppBuilder addSearchPaperView() {
        views.addTab("search paper", SearchPaperApp.createSearchPaperUseCaseView(dataAccess, userId));
        return this;
    }

    /**
     * Adds gene management ("Manage genes" + "Gene graph") as a tab.
     */
    public AppBuilder addGeneManagementView() {
        views.addTab("genes", geneWorkspace());
        return this;
    }

    public AppBuilder addOrganizePaperView() {
        organizeView = new OrganizePaperView(organizeViewModel);
        views.addTab(OrganizePaperViewModel.VIEW_NAME, organizeView);
        return this;
    }

    public AppBuilder addOrganizePaperUseCase() {
        final OrganizePaperController controller = new OrganizePaperController(new OrganizePaperInputBoundary() {
            @Override
            public void load() {
                withCurrentGenes(OrganizePaperInteractor::load);
            }

            @Override
            public void execute(OrganizePaperInputData input) {
                withCurrentGenes(interactor -> interactor.execute(input));
            }
        });
        organizeView.setOrganizePaperController(controller);
        views.addChangeListener(event -> {
            if (views.getSelectedComponent() == organizeView) {
                controller.load();
            }
        });
        // Returning from Manage genes can reveal the same selected paper tab.
        views.addHierarchyListener(event -> {
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && views.isShowing() && views.getSelectedComponent() == organizeView) {
                controller.load();
            }
        });
        controller.load();
        return this;
    }

    // Resolve the active DAO on every action, including after retrying a failed gene-file load.
    private void withCurrentGenes(Consumer<OrganizePaperInteractor> action) {
        final OrganizePaperPresenter presenter = new OrganizePaperPresenter(organizeViewModel);
        try {
            action.accept(new OrganizePaperInteractor(
                    dataAccess, currentGenes.get(), presenter, userId));
        } catch (IllegalStateException error) {
            presenter.prepareFailView(error.getMessage());
        }
    }

    public AppBuilder addViewSavedPapersView() {
        viewSavedPapersView = new ViewSavedPapersView(viewSavedPapersViewModel);
        views.addTab(ViewSavedPapersViewModel.VIEW_NAME, viewSavedPapersView);
        return this;
    }

    public AppBuilder addViewSavedPapersUseCase() {
        final ViewSavedPapersPresenter presenter = new ViewSavedPapersPresenter(viewSavedPapersViewModel);
        final ViewSavedPapersInteractor interactor = new ViewSavedPapersInteractor(dataAccess, presenter, userId);
        final ViewSavedPapersController controller = new ViewSavedPapersController(interactor);
        viewSavedPapersView.setViewSavedPapersController(controller);
        final interface_adapter.view_papers_by_gene.ViewPapersByGeneViewModel geneModel =
                new interface_adapter.view_papers_by_gene.ViewPapersByGeneViewModel();
        final interface_adapter.view_papers_by_gene.ViewPapersByGenePresenter genePresenter =
                new interface_adapter.view_papers_by_gene.ViewPapersByGenePresenter(geneModel);
        final view.ViewPapersByGeneView geneView = new view.ViewPapersByGeneView(geneModel);
        geneView.setController(new interface_adapter.view_papers_by_gene.ViewPapersByGeneController(input -> {
            try {
                new use_case.view_papers_by_gene.ViewPapersByGeneInteractor(
                        dataAccess, currentGenes.get(), genePresenter, userId).execute(input);
            } catch (IllegalStateException error) {
                genePresenter.prepareFailView("Could not load genes. Please try again.");
            }
        }));
        viewSavedPapersView.connectGeneSearch(geneView);
        views.addChangeListener(event -> {
            if (views.getSelectedComponent() == viewSavedPapersView) {
                controller.execute();
            }
        });
        controller.execute();
        return this;
    }

    public AppBuilder addLibraryRemovalUseCase() {
        final RemovePaperViewModel model = new RemovePaperViewModel();
        final RemovePaperController controller = new RemovePaperController(
                new RemovePaperInteractor(dataAccess, new RemovePaperPresenter(model), userId));
        viewSavedPapersView.connectRemovePaper(controller, model);
        return this;
    }

    private GeneWorkspace geneWorkspace() {
        if (geneWorkspace == null) {
            final Path directory = Path.of(System.getProperty("user.home"), ".csc207-gene-demo");
            geneWorkspace = GeneWorkspace.forDemo(directory, geneId -> {
                final entity.PaperLibrary library = dataAccess.loadLibrary(userId);
                return library.getSavedUrls().stream()
                        .anyMatch(url -> library.getGeneTags(url).contains(geneId));
            });
        }
        return geneWorkspace;
    }

    /**
     * Adds the PDF column and an Open PDF button to My Library, using the OpenPdf use case.
     */
    public AppBuilder addLibraryOpenPdfUseCase() {
        final OpenPdfViewModel model = new OpenPdfViewModel();
        final OpenPdfController controller = new OpenPdfController(
                new OpenPdfInteractor(pdfDataAccess, new OpenPdfPresenter(model), userId));
        viewSavedPapersView.connectOpenPdf(controller, model,
                url -> pdfDataAccess.loadPdfLibrary(userId).getPdfIdForPaper(url),
                url -> {
                    final PdfLibrary pdfs = pdfDataAccess.loadPdfLibrary(userId);
                    final String pdfId = pdfs.getPdfIdForPaper(url);
                    return pdfId == null ? null : pdfs.getPdf(pdfId).getFileName();
                });
        return this;
    }

    JTabbedPane buildPanel() {
        return views;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Personal Paper Library");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(views);
        final FontScaleManager fontScaleManager = new FontScaleManager();
        application.setJMenuBar(fontScaleManager.createMenuBar(application));
        views.addChangeListener(event -> fontScaleManager.applyCurrentScale(views));
        return application;
    }
}
