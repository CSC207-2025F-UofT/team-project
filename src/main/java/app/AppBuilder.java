
package app;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import interface_adapter.ViewManagerModel;
import interface_adapter.browse.BrowseController;
import interface_adapter.browse.BrowsePresenter;
import interface_adapter.browse.BrowseViewModel;
import interface_adapter.play_quiz.PlayQuizController;
import interface_adapter.play_quiz.PlayQuizPresenter;
import interface_adapter.play_quiz.PlayQuizViewModel;
import interface_adapter.create_quiz.CreateQuizController;
import interface_adapter.create_quiz.CreateQuizPresenter;
import interface_adapter.view_results.ViewResultsController;
import interface_adapter.view_results.ViewResultsPresenter;
import interface_adapter.view_results.ViewResultsViewModel;
import use_case.browse.BrowseDataAccessInterface;
import use_case.browse.BrowseInputBoundary;
import use_case.browse.BrowseInteractor;
import use_case.browse.BrowseOutputBoundary;
import use_case.play_quiz.PlayQuizDataAccessInterface;
import use_case.play_quiz.PlayQuizInputBoundary;
import use_case.play_quiz.PlayQuizInteractor;
import use_case.play_quiz.PlayQuizOutputBoundary;
import use_case.create_quiz.CreateQuizInputBoundary;
import use_case.create_quiz.CreateQuizOutputBoundary;
import use_case.create_quiz.CreateQuizInteractor;
import use_case.create_quiz.FetchQuestionsDataAccessInterface;
import use_case.create_quiz.SaveQuizDataAccessInterface;
import use_case.view_results.ViewResultsDataAccessInterface;
import use_case.view_results.ViewResultsInputBoundary;
import use_case.view_results.ViewResultsInteractor;
import use_case.view_results.ViewResultsOutputBoundary;
import view.BrowseView;
import view.PlayQuizView;
import view.CreateQuizView;
import view.ViewManager;
import view.ViewResultsView;


/**
 * Builds the app: creates every object and connects them. This is the only
 * class that knows about all the layers. Each teammate adds their own
 * add...View() and add...UseCase() methods here.
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final PlayQuizDataAccessInterface playQuizDataAccessObject;
    private final BrowseDataAccessInterface browseDataAccessObject;

    private BrowseViewModel browseViewModel;
    private BrowseView browseView;
    private BrowseController browseController;

    private PlayQuizViewModel playQuizViewModel;
    private PlayQuizView playQuizView;

    private ViewResultsDataAccessInterface viewResultsDataAccessObject;
    private ViewResultsViewModel viewResultsViewModel;
    private ViewResultsView viewResultsView;

    // Create Quiz components from implementation (PR #8).
    private CreateQuizView createQuizView;
    private final FetchQuestionsDataAccessInterface fetchQuestionsDataAccessObject;
    private final SaveQuizDataAccessInterface saveQuizDataAccessObject;

    /**
     * Creates the builder.
     *
     * Extended during Browse/Create Quiz integration to include
     * API gateway and a separate interface for saving quizzes.
     *
     * @param playQuizDataAccessObject storage used by Play Quiz
     * @param browseDataAccessObject storage used by Browse
     * @param fetchQuestionsDataAccessObject API gateway used by Create Quiz
     * @param saveQuizDataAccessObject storage used to save created quizzes
     */
    public AppBuilder(PlayQuizDataAccessInterface playQuizDataAccessObject,
                      BrowseDataAccessInterface browseDataAccessObject,
                      FetchQuestionsDataAccessInterface fetchQuestionsDataAccessObject,
                      SaveQuizDataAccessInterface saveQuizDataAccessObject, 
                      ViewResultsDataAccessInterface viewResultsDataAccessObject) {
        this.playQuizDataAccessObject = playQuizDataAccessObject;
        this.browseDataAccessObject = browseDataAccessObject;
        this.fetchQuestionsDataAccessObject = fetchQuestionsDataAccessObject;
        this.saveQuizDataAccessObject = saveQuizDataAccessObject;
                this.viewResultsDataAccessObject = viewResultsDataAccessObject;
        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Adds the Browse view (the home screen).
     * @return this builder
     */
    public AppBuilder addBrowseView() {
        browseViewModel = new BrowseViewModel();
        browseView = new BrowseView(browseViewModel);
        cardPanel.add(browseView, browseView.getViewName());
        return this;
    }

    /**
     * Adds the Browse use case. Call addBrowseView() first.
     * @return this builder
     */
    public AppBuilder addBrowseUseCase() {
        final BrowseOutputBoundary presenter = new BrowsePresenter(browseViewModel, viewManagerModel);
        final BrowseInputBoundary interactor = new BrowseInteractor(browseDataAccessObject, presenter);
        browseController = new BrowseController(interactor);
        browseView.setBrowseController(browseController);
        return this;
    }

    /**
     * Adds the Play Quiz view.
     * @return this builder
     */
    public AppBuilder addPlayQuizView() {
        playQuizViewModel = new PlayQuizViewModel();
        playQuizView = new PlayQuizView(playQuizViewModel);
        cardPanel.add(playQuizView, playQuizView.getViewName());
        return this;
    }

    /**
     * Adds the Play Quiz use case and connects it to Browse: "Play Selected Quiz"
     * starts the chosen quiz, and Back returns to Browse.
     * Call addBrowseView() and addPlayQuizView() first.
     * @return this builder
     */
    public AppBuilder addPlayQuizUseCase() {
        final PlayQuizOutputBoundary presenter =
                new PlayQuizPresenter(playQuizViewModel, viewManagerModel, browseViewModel.getViewName());
        final PlayQuizInputBoundary interactor = new PlayQuizInteractor(playQuizDataAccessObject, presenter);
        final PlayQuizController playQuizController = new PlayQuizController(interactor);
        playQuizView.setPlayQuizController(playQuizController);
        browseView.setPlayAction(playQuizController::startQuiz);
        return this;
    }

    /**
     * Adds the Create Quiz view.
     * Originally implemented in PR #8.
     *
     * Updated during Browse integration so that the Create Quiz button
     * opens this view, and returning from Create Quiz refreshes the
     * saved quiz list.
     *
     * Call addBrowseView() and addBrowseUseCase() first.
     * @return this builder
     */
    public AppBuilder addCreateQuizView() {
        createQuizView = new CreateQuizView();

        // Browse -> Create Quiz (Use Case 4 integration).
        browseView.setCreateAction(() -> {
            viewManagerModel.setState(createQuizView.getViewName());
            viewManagerModel.firePropertyChanged();
        });

        // Existing navigation callback now returns to Browse
        // instead of going directly to the Play Quiz screen.
        createQuizView.setNavigateToPlay(browseController::refresh);

        cardPanel.add(createQuizView, createQuizView.getViewName());
        return this;
    }

    /**
     * Adds the Create Quiz use case. Call addCreateQuizView() first.
     * Originally implemented in PR #8.
     *
     * Retains updated implementation where quiz saving
     * is handled by the interactor instead of the controller.
     * Uses the shared JSON storage through SaveQuizDataAccessInterface.
     *
     * @return this builder
     */
    public AppBuilder addCreateQuizUseCase() {
        final CreateQuizOutputBoundary presenter = new CreateQuizPresenter(createQuizView);

        // Pass the save data access object directly into the interactor.
        final CreateQuizInputBoundary interactor = new CreateQuizInteractor(
                fetchQuestionsDataAccessObject,
                saveQuizDataAccessObject,
                presenter
        );

        // The controller only takes the interactor.
        createQuizView.setController(new CreateQuizController(interactor));

        return this;
    }

        /**
     * Adds the View Results view.
     * @return this builder
     */
    public AppBuilder addViewResultsView() {
        viewResultsViewModel = new ViewResultsViewModel();
        viewResultsView = new ViewResultsView(viewResultsViewModel);
        cardPanel.add(viewResultsView, viewResultsView.getViewName());
        return this;
    }

    /**
     * Adds the View Results use case and connects it to Play Quiz and Browse.
     * Call the Browse, Play Quiz and View Results addView methods first.
     * @return this builder
     */
    public AppBuilder addViewResultsUseCase() {
        final ViewResultsOutputBoundary presenter =
                new ViewResultsPresenter(viewResultsViewModel, viewManagerModel);
        final ViewResultsInputBoundary interactor =
                new ViewResultsInteractor(viewResultsDataAccessObject, presenter);
        final ViewResultsController controller = new ViewResultsController(interactor);
        playQuizView.setViewResultsController(controller);
        browseView.setResultsAction(controller::execute);
        viewResultsView.setDoneAction(() -> {
            viewManagerModel.setState(browseView.getViewName());
            viewManagerModel.firePropertyChanged();
        });
        return this;
    }

    /**
     * Creates the window, shows the Browse screen and loads the saved quizzes.
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Trivia Studio");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        viewManagerModel.setState(browseView.getViewName());
        viewManagerModel.firePropertyChanged();
        browseController.refresh();
        return application;
    }
}
