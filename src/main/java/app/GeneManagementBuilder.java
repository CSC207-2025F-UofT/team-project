package app;

import interface_adapter.gene.*;
import use_case.gene.*;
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