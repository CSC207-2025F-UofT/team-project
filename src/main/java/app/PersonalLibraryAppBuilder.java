package app;

import data_access.GeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperPresenter;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersPresenter;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import use_case.gene.GeneDataAccessInterface;
import use_case.organize_paper.OrganizePaperInteractor;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.view_saved_papers.ViewSavedPapersInteractor;
import view.FontScaleManager;
import view.OrganizePaperView;
import view.ViewSavedPapersView;

/**
 * Assembles the views and use cases using one personal library.
 */
public class PersonalLibraryAppBuilder {
    private final InMemoryPaperLibraryDataAccess dataAccess = new InMemoryPaperLibraryDataAccess();
    private final String userId;
    private final GeneDataAccessInterface geneDataAccess;
    private final OrganizePaperViewModel organizeViewModel = new OrganizePaperViewModel();
    private OrganizePaperView organizeView;
    private final JTabbedPane views = new JTabbedPane();
    private final ViewSavedPapersViewModel viewSavedPapersViewModel = new ViewSavedPapersViewModel();
    private ViewSavedPapersView viewSavedPapersView;

    public PersonalLibraryAppBuilder(String userId) {
        this(userId, new GeneDataAccessObject());
    }

    public PersonalLibraryAppBuilder(String userId, GeneDataAccessInterface geneDataAccess) {
        this.userId = userId;
        this.geneDataAccess = geneDataAccess;
    }

    public PersonalLibraryAppBuilder addSearchPaperView() {
        views.addTab("Search Papers", SearchPaperApp.createSearchPaperUseCaseView(dataAccess, userId));
        return this;
    }

    public PersonalLibraryAppBuilder addOrganizePaperView() {
        organizeView = new OrganizePaperView(organizeViewModel);
        views.addTab(OrganizePaperViewModel.VIEW_NAME, organizeView);
        return this;
    }

    public PersonalLibraryAppBuilder addOrganizePaperUseCase() {
        final OrganizePaperPresenter presenter = new OrganizePaperPresenter(organizeViewModel);
        final OrganizePaperInteractor interactor = new OrganizePaperInteractor(
                dataAccess, geneDataAccess, presenter, userId);
        final OrganizePaperController controller = new OrganizePaperController(interactor);
        organizeView.setOrganizePaperController(controller);
        views.addChangeListener(event -> {
            if (views.getSelectedComponent() == organizeView) {
                controller.load();
            }
        });
        controller.load();
        return this;
    }

    public PersonalLibraryAppBuilder addViewSavedPapersView() {
        viewSavedPapersView = new ViewSavedPapersView(viewSavedPapersViewModel);
        views.addTab(ViewSavedPapersViewModel.VIEW_NAME, viewSavedPapersView);
        return this;
    }

    public PersonalLibraryAppBuilder addViewSavedPapersUseCase() {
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
                        dataAccess, geneDataAccess, genePresenter, userId).execute(input);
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

    public PersonalLibraryAppBuilder addLibraryRemovalUseCase() {
        final RemovePaperViewModel model = new RemovePaperViewModel();
        final RemovePaperController controller = new RemovePaperController(
                new RemovePaperInteractor(dataAccess, new RemovePaperPresenter(model), userId));
        viewSavedPapersView.connectRemovePaper(controller, model);
        return this;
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
