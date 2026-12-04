package app;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import ViewManager.ViewManager;
import ViewManager.ViewManagerModel;
import data_access.*;
import interface_adapter.AttentionTest.*;
import data_access.SupabaseCognitiveDataAccessObject;
import data_access.SupabaseUserDataAccessObject;
import interface_adapter.Loggedin.LoggedInPresenter;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.Loggedin.get_dataController;
import interface_adapter.Login.LoginController;
import interface_adapter.Login.LoginPresenter;
import interface_adapter.Login.LoginViewModel;
import interface_adapter.MemoryTest.*;
import interface_adapter.Signup.SignupController;
import interface_adapter.Signup.SignupPresenter;
import interface_adapter.Signup.SignupViewModel;
import interface_adapter.add_mood.*;
import interface_adapter.add_productivity.*;
import interface_adapter.add_mood.AddMoodPresenter;
import interface_adapter.add_mood.AddMoodController;
import interface_adapter.add_mood.MoodInputViewModel;
import interface_adapter.add_productivity.AddProductivityController;
import interface_adapter.TestSelection.TestSelectionController;
import interface_adapter.TestSelection.TestSelectionPresenter;
import interface_adapter.TestSelection.TestSelectionViewModel;
import interface_adapter.add_productivity.AddProductivityPresenter;
import interface_adapter.add_productivity.ProductivityInputViewModel;
import use_case.AttentionTest.AttentionTestInputBoundary;
import use_case.AttentionTest.AttentionTestInteractor;
import use_case.AttentionTest.AttentionTestOutputBoundary;
import use_case.MemoryTest.MemoryTestInputBoundary;
import use_case.MemoryTest.MemoryTestInteractor;
import use_case.MemoryTest.MemoryTestOutputBoundary;
import use_case.TestSelection.TestSelectionInputBoundary;
import use_case.TestSelection.TestSelectionInteractor;
import use_case.TestSelection.TestSelectionOutputBoundary;
import interface_adapter.add_mood.*;
import interface_adapter.add_productivity.*;
import interface_adapter.view_graph.ViewGraphController;
import interface_adapter.view_graph.ViewGraphPresenter;
import interface_adapter.view_graph.ViewGraphViewModel;
import use_case.view_graph.ViewGraphInputBoundry;
import use_case.view_graph.ViewGraphInteractor;
import use_case.view_graph.ViewGraphOutputBoundry;
import use_case.view_graph.ViewGraphOutputData;
import use_case.get_data.get_dataInputBoundary;
import use_case.get_data.get_dataInteractor;
import use_case.get_data.get_dataOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.add_mood.*;
import use_case.add_productivity.*;
import view.LoggedinView;
import view.LoginView;
import view.SignupView;
import view.*;

/**
 * Builds the application: views, view models, use cases and data access.
 */
public class AppBuilder {
    // TODO nika here, i had an idea that we can intentionally make big fonts to make our porgram more accessible. do this if we have enough time?
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // To run without the network, swap this for InMemoryUserDataAccessObject
    // (it implements both the signup and login data-access interfaces).
    private final SupabaseUserDataAccessObject userDataAccessObject = new SupabaseUserDataAccessObject();
    private final SupabaseCognitiveDataAccessObject cognitiveDataAccessObject =
            new SupabaseCognitiveDataAccessObject();

    // for memory test only
    final MemoryTestDataAccessInterface memoryTestDataAccessObject = new MemoryTestDataAccessInterface();

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginView loginView;
    private LoginViewModel loginViewModel;
    private LoggedinView loggedinView;
    private LoggedinViewModel loggedinViewModel;

    private MoodInputView moodInputView;
    private MoodInputViewModel moodInputViewModel;
    private ProductivityInputView productivityInputView;
    private ProductivityInputViewModel productivityInputViewModel;


    // user view graph view model
    private ViewGraphViewModel viewGraphViewModel;
    private UserViewGraphView viewGraphView;

    // cognitive tests views, view models
    private TestSelectionView testSelectionView;
    private TestSelectionViewModel testSelectionViewModel;
    private MemoryTestViewModel memoryTestViewModel;
    private AttentionTestViewModel attentionTestViewModel;
    private MemorizationView memorizationView;
    private AttentionTestView attentionTestView;
    private AnsweringView answeringView;
    private MemoryTestResultsView memoryTestResultsView;
    private AttentionTestResultsView attentionTestResultsView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedinView() {
        loggedinViewModel = new LoggedinViewModel();
        loggedinView = new LoggedinView(loggedinViewModel);
        cardPanel.add(loggedinView, LoggedinViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addMoodInputView() {
        moodInputViewModel = new MoodInputViewModel();
        moodInputView = new MoodInputView(moodInputViewModel);
        cardPanel.add(moodInputView, MoodInputViewModel.VIEW_NAME);
        return this;
    }
    public AppBuilder addProductivityInputView() {
        productivityInputViewModel = new ProductivityInputViewModel();
        productivityInputView = new ProductivityInputView(productivityInputViewModel);
        cardPanel.add(productivityInputView, ProductivityInputViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addViewGraphView() {
        viewGraphViewModel = new ViewGraphViewModel();
        viewGraphView = new UserViewGraphView(viewGraphViewModel, viewManagerModel);
        cardPanel.add(viewGraphView, ViewGraphViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary presenter =
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary interactor = new SignupInteractor(userDataAccessObject, presenter);
        signupView.setSignupController(new SignupController(interactor));
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary presenter =
                new LoginPresenter(viewManagerModel, loginViewModel, loggedinViewModel);
        final LoginInputBoundary interactor = new LoginInteractor(userDataAccessObject, presenter);
        loginView.setLoginController(new LoginController(interactor));
        return this;
    }

    public AppBuilder addGetDataUseCase() {
        final get_dataOutputBoundary presenter = new LoggedInPresenter(viewManagerModel, loggedinViewModel,
                moodInputViewModel, productivityInputViewModel, testSelectionViewModel, viewGraphViewModel);
        final get_dataInputBoundary interactor = new get_dataInteractor(cognitiveDataAccessObject, presenter);
        loggedinView.setGetDataController(new get_dataController(interactor));
        return this;
    }

    public AppBuilder addMoodInputUseCase() {
        final AddMoodOutputBoundary presenter =
                new AddMoodPresenter(moodInputViewModel, viewManagerModel);
        final AddMoodInputBoundary interactor = new AddMoodInteractor(cognitiveDataAccessObject, presenter);
        moodInputView.setController(new AddMoodController(interactor));
        return this;
    }

    public AppBuilder addProductivityUseCase(){
        final AddProductivityOutputBoundary presenter =
                new AddProductivityPresenter(productivityInputViewModel, viewManagerModel);
        final AddProductivityInputBoundary interactor = new AddProductivityInteractor(cognitiveDataAccessObject,
                presenter);
        productivityInputView.setController(new AddProductivityController(interactor));
        return this;
    }

    public AppBuilder addViewGraphUseCase() {
        final ViewGraphOutputBoundry presenter = new ViewGraphPresenter(viewManagerModel,
                viewGraphViewModel, loggedinViewModel);
        final ViewGraphInputBoundry interactor = new ViewGraphInteractor(cognitiveDataAccessObject,
                presenter);
        viewGraphView.setController(new ViewGraphController(interactor));
        return this;
    }

    public AppBuilder addTestSelectionView()
    {
        testSelectionViewModel = new TestSelectionViewModel();
        testSelectionView = new TestSelectionView(testSelectionViewModel);
        cardPanel.add(testSelectionView, testSelectionViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addTestSelectionUseCase()
    {
        final TestSelectionOutputBoundary testSelectionOutputBoundary = new TestSelectionPresenter(viewManagerModel,
                testSelectionViewModel, memoryTestViewModel, attentionTestViewModel, loggedinViewModel);


        final TestSelectionInputBoundary testSelectionInteractor = new TestSelectionInteractor(
                cognitiveDataAccessObject, testSelectionOutputBoundary);

        TestSelectionController controller = new TestSelectionController(testSelectionInteractor);
        testSelectionView.setTestSelectionController(controller);
        return this;
    }

    public AppBuilder addMemoryTestView() {
        memoryTestViewModel = new MemoryTestViewModel();

        memorizationView = new MemorizationView(memoryTestViewModel);
        answeringView = new AnsweringView(memoryTestViewModel);
        memoryTestResultsView = new MemoryTestResultsView(memoryTestViewModel);

        cardPanel.add(memorizationView, MemoryTestGameState.MEMORIZATION.name());
        cardPanel.add(answeringView, MemoryTestGameState.ANSWER.name());
        cardPanel.add(memoryTestResultsView, MemoryTestGameState.MEMORY_TEST_RESULTS.name());
        return this;
    }

    public AppBuilder addMemoryTestUseCase() {
        MemoryTestOutputBoundary memoryTestOutputBoundary =
                new MemoryTestPresenter(memoryTestViewModel, viewManagerModel, loggedinViewModel);

        MemoryTestInputBoundary memoryTestInteractor =
                new MemoryTestInteractor(
                        memoryTestOutputBoundary,
                        memoryTestDataAccessObject,
                        cognitiveDataAccessObject

                );

        MemoryTestController memoryTestController = new MemoryTestController(memoryTestInteractor);

        memorizationView.setMemoryTestController(memoryTestController);
        answeringView.setMemoryTestController(memoryTestController);
        memoryTestResultsView.setMemoryTestController(memoryTestController);
        return this;
    }

    public AppBuilder addAttentionTestView() {
        attentionTestViewModel = new AttentionTestViewModel();

        attentionTestView = new AttentionTestView(attentionTestViewModel);
        attentionTestResultsView = new AttentionTestResultsView(attentionTestViewModel);

        cardPanel.add(attentionTestView, AttentionTestGameState.PLAY.name());
        cardPanel.add(attentionTestResultsView, AttentionTestGameState.ATTENTION_TEST_RESULTS.name());
        return this;
    }

    public AppBuilder addAttentionTestUseCase() {
        AttentionTestOutputBoundary attentionTestOutputBoundary =
                new AttentionTestPresenter(attentionTestViewModel, viewManagerModel, loggedinViewModel);

        AttentionTestInputBoundary attentionTestInteractor =
                new AttentionTestInteractor(attentionTestOutputBoundary, cognitiveDataAccessObject);

        AttentionTestController attentionTestController = new AttentionTestController(attentionTestInteractor);

        attentionTestView.setAttentionTestController(attentionTestController);
        attentionTestResultsView.setAttentionTestController(attentionTestController);
        return this;
    }
    /**
     * Builds the application window, starting on the signup view.
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Cognitive Tracker");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        // TestSelectionViewModel.VIEW_NAME for testing cognitive tests
        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);

        return application;
    }
}
