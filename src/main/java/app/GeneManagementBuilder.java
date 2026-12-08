package app;

import interface_adapter.gene.GeneController;
import interface_adapter.gene.GeneInteractionController;
import interface_adapter.gene.GeneInteractionPresenter;
import interface_adapter.gene.GeneInteractionViewModel;
import interface_adapter.gene.GenePresenter;
import interface_adapter.gene.GeneViewModel;
import use_case.gene.GeneDataAccessInterface;
import use_case.gene.GeneFactory;
import use_case.gene.GeneInteractionDataAccessInterface;
import use_case.gene.GeneInteractionFactory;
import use_case.gene.GeneInteractionInteractor;
import use_case.gene.GeneInteractor;
import use_case.gene.GenePaperReferenceDataAccessInterface;
import view.GeneManagementView;

public class GeneManagementBuilder {

    private final GeneDataAccessInterface geneDAO;

    private final GeneInteractionDataAccessInterface interactionDAO;

    private final GenePaperReferenceDataAccessInterface paperReferenceDAO;

    private final GeneViewModel geneViewModel =
            new GeneViewModel();

    private final GeneInteractionViewModel interactionViewModel =
            new GeneInteractionViewModel();

    private GeneManagementView view;

    public GeneManagementBuilder(
            GeneDataAccessInterface geneDAO,
            GeneInteractionDataAccessInterface interactionDAO,
            GenePaperReferenceDataAccessInterface paperReferenceDAO) {

        this.geneDAO = geneDAO;
        this.interactionDAO = interactionDAO;
        this.paperReferenceDAO = paperReferenceDAO;
    }

    public GeneManagementView build() {

        if (view != null) {
            return view;
        }

        // 1. Factories
        GeneFactory geneFactory = new GeneFactory();

        GeneInteractionFactory interactionFactory =
                new GeneInteractionFactory();

        // 2. Presenters
        GenePresenter genePresenter =
                new GenePresenter(geneViewModel);

        GeneInteractionPresenter interactionPresenter =
                new GeneInteractionPresenter(interactionViewModel);

        // 3. Interactors
        GeneInteractor geneInteractor =
                new GeneInteractor(
                        geneDAO,
                        interactionDAO,
                        paperReferenceDAO,
                        geneFactory,
                        genePresenter);

        GeneInteractionInteractor interactionInteractor =
                new GeneInteractionInteractor(
                        geneDAO,
                        interactionDAO,
                        interactionFactory,
                        interactionPresenter);

        // 4. Controllers
        GeneController geneController =
                new GeneController(geneInteractor);

        GeneInteractionController interactionController =
                new GeneInteractionController(interactionInteractor);

        // 5. Shared View
        view = new GeneManagementView(
                geneController,
                interactionController,
                geneViewModel,
                interactionViewModel);

        // 6. Initial data loading
        view.refreshData();

        return view;
    }

    public GeneViewModel getGeneViewModel() {
        return geneViewModel;
    }

    public GeneInteractionViewModel getInteractionViewModel() {
        return interactionViewModel;
    }
}