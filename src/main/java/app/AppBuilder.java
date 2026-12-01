package app;

import data_access.InMemoryPaperLibraryDataAccess;
import data_access.GeneDataAccessObject;
import use_case.gene.GeneDataAccessInterface;
import use_case.organize_paper.OrganizePaperInteractor;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperPresenter;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import view.OrganizePaperView;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.search_paper.SearchPaperState;
import interface_adapter.search_paper.SearchPaperViewModel;
import entity.Paper;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.save_paper.SavePaperInteractor;
import view.RemovePaperView;
import view.SavePaperView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.util.ArrayList;
import java.util.List;

/** Assembles the views and use cases using one personal library. */
public class AppBuilder {
    private final InMemoryPaperLibraryDataAccess dataAccess;
    private final String userId;
    private final GeneDataAccessInterface geneDataAccess;
    private final OrganizePaperViewModel organizeViewModel = new OrganizePaperViewModel();
    private OrganizePaperView organizeView;
    private final JTabbedPane views = new JTabbedPane();
    private final SavePaperViewModel saveViewModel = new SavePaperViewModel();
    private final RemovePaperViewModel removeViewModel = new RemovePaperViewModel();
    private SavePaperView saveView;
    private RemovePaperView removeView;

    public AppBuilder(String userId) {
        this(userId, new GeneDataAccessObject());
    }

    public AppBuilder(String userId, GeneDataAccessInterface geneDataAccess) {
        this(userId, geneDataAccess, new InMemoryPaperLibraryDataAccess());
    }

    AppBuilder(String userId, GeneDataAccessInterface geneDataAccess, InMemoryPaperLibraryDataAccess dataAccess) {
        this.userId = userId;
        this.geneDataAccess = geneDataAccess;
        this.dataAccess = dataAccess;
    }

    AppBuilder addSearchPaperView() {
        SearchPaperViewModel search = new SearchPaperViewModel();
        search.addPropertyChangeListener(event -> SwingUtilities.invokeLater(() -> {
            List<Paper> papers = new ArrayList<>();
            for (SearchPaperState.PaperEntry item : search.getState().getResults()) {
                papers.add(new Paper(item.getTitle(), List.of(item.getAuthors()), item.getLink(), List.of()));
            }
            setSearchResults(papers);
        }));
        views.addTab("Search papers", SearchPaperApp.createSearchPaperUseCaseView(search));
        return this;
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

    public AppBuilder addOrganizePaperView() {
        organizeView = new OrganizePaperView(organizeViewModel);
        views.addTab(OrganizePaperViewModel.VIEW_NAME, organizeView);
        return this;
    }

    public AppBuilder addOrganizePaperUseCase() {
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

    public JFrame build() {
        final JFrame application = new JFrame("Personal Paper Library");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(views);
        return application;
    }

    JTabbedPane buildPanel() {
        return views;
    }
}
