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
import use_case.view_results.ViewResultsDataAccessInterface;
import use_case.view_results.ViewResultsInputBoundary;
import use_case.view_results.ViewResultsInteractor;
import use_case.view_results.ViewResultsOutputBoundary;
import view.BrowseView;
import view.PlayQuizView;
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
  private final ViewResultsDataAccessInterface viewResultsDataAccessObject;

  private BrowseViewModel browseViewModel;
  private BrowseView browseView;
  private BrowseController browseController;

  private PlayQuizViewModel playQuizViewModel;
  private PlayQuizView playQuizView;

  private ViewResultsViewModel viewResultsViewModel;
  private ViewResultsView viewResultsView;

  /**
   * Creates the builder.
   * @param playQuizDataAccessObject storage used by Play Quiz
   * @param browseDataAccessObject storage used by Browse
   * @param viewResultsDataAccessObject storage used by View Results
   */
  public AppBuilder(PlayQuizDataAccessInterface playQuizDataAccessObject,
                    BrowseDataAccessInterface browseDataAccessObject,
                    ViewResultsDataAccessInterface viewResultsDataAccessObject) {
    this.playQuizDataAccessObject = playQuizDataAccessObject;
    this.browseDataAccessObject = browseDataAccessObject;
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
   * Call all three addView methods first.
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