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
import use_case.create_quiz.*;
import use_case.browse.BrowseDataAccessInterface;
import use_case.browse.BrowseInputBoundary;
import use_case.browse.BrowseInteractor;
import use_case.browse.BrowseOutputBoundary;
import use_case.play_quiz.PlayQuizDataAccessInterface;
import use_case.play_quiz.PlayQuizInputBoundary;
import use_case.play_quiz.PlayQuizInteractor;
import use_case.play_quiz.PlayQuizOutputBoundary;
import view.BrowseView;
import view.PlayQuizView;
import view.ViewManager;

import interface_adapter.create_quiz.CreateQuizController;
import interface_adapter.create_quiz.CreateQuizPresenter;
import view.CreateQuizView;
import use_case.create_quiz.SaveQuizDataAccessInterface;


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

    private PlayQuizViewModel playQuizViewModel;
    private PlayQuizView playQuizView;
    private CreateQuizView createQuizView;
    private final FetchQuestionsDataAccessInterface fetchQuestionsDataAccessObject;

    public AppBuilder(PlayQuizDataAccessInterface playQuizDataAccessObject, FetchQuestionsDataAccessInterface fetchQuestionsDataAccessObject) {
        this.playQuizDataAccessObject = playQuizDataAccessObject;
        this.fetchQuestionsDataAccessObject = fetchQuestionsDataAccessObject;

        cardPanel.setLayout(cardLayout);
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Adds the Play Quiz view.
     *
     * @return this builder
     */
    public AppBuilder addPlayQuizView() {
        playQuizViewModel = new PlayQuizViewModel();
        playQuizView = new PlayQuizView(playQuizViewModel);
        cardPanel.add(playQuizView, playQuizView.getViewName());
        return this;
    }

    /**
     * Adds the Play Quiz use case. Call addPlayQuizView() first.
     *
     * @return this builder
     */
    public AppBuilder addPlayQuizUseCase() {
        final PlayQuizOutputBoundary presenter = new PlayQuizPresenter(playQuizViewModel, viewManagerModel);
        final PlayQuizInputBoundary interactor = new PlayQuizInteractor(playQuizDataAccessObject, presenter);
        playQuizView.setPlayQuizController(new PlayQuizController(interactor));
        return this;
    }

    /**
     * Adds the Play Quiz view.
     * @return this builder
     */

    public AppBuilder addCreateQuizView() {
        createQuizView = new CreateQuizView();

        // NEW: Tell the view how to switch to the Play screen
        createQuizView.setNavigateToPlay(() -> {
            viewManagerModel.setState(playQuizView.getViewName());
            viewManagerModel.firePropertyChanged();
        });

        cardPanel.add(createQuizView, createQuizView.getViewName());
        return this;
    }

    /**
     * Adds the Create Quiz use case. Call addCreateQuizView() first.
     * @return this builder
     */

    public AppBuilder addCreateQuizUseCase() {
        CreateQuizOutputBoundary presenter = new CreateQuizPresenter(createQuizView);

        // Pass the save data access object directly into the interactor now!
        CreateQuizInputBoundary interactor = new CreateQuizInteractor(
                fetchQuestionsDataAccessObject,
                (SaveQuizDataAccessInterface) playQuizDataAccessObject,
                presenter
        );

        // The controller only takes the interactor now
        createQuizView.setController(new CreateQuizController(interactor));

        return this;
    }


    /**
     * Creates the window and shows the first view.
     *
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Trivia Studio");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        // Change this line inside build():
        viewManagerModel.setState(createQuizView.getViewName()); // was playQuizView.getViewName()
        viewManagerModel.firePropertyChanged();
        return application;
    }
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

  /**
   * Creates the builder.
   * @param playQuizDataAccessObject storage used by Play Quiz
   * @param browseDataAccessObject storage used by Browse
   */
  public AppBuilder(PlayQuizDataAccessInterface playQuizDataAccessObject,
                    BrowseDataAccessInterface browseDataAccessObject) {
    this.playQuizDataAccessObject = playQuizDataAccessObject;
    this.browseDataAccessObject = browseDataAccessObject;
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