package ForTestingCognitiveTests;

import ViewManager.ViewManager;
import ViewManager.ViewManagerModel;
import data_access.MemoryTestDataAccessInterface;
import data_access.SupabaseUserDataAccessObject;
import entities.RegularUser;
import interface_adapter.AttentionTest.AttentionTestController;
import interface_adapter.AttentionTest.AttentionTestGameState;
import interface_adapter.AttentionTest.AttentionTestPresenter;
import interface_adapter.AttentionTest.AttentionTestViewModel;
import interface_adapter.MemoryTest.*;
import use_case.AttentionTest.AttentionTestInputBoundary;
import use_case.AttentionTest.AttentionTestInteractor;
import use_case.AttentionTest.AttentionTestOutputBoundary;
import use_case.MemoryTest.MemoryTestInputBoundary;
import use_case.MemoryTest.MemoryTestInteractor;
import use_case.MemoryTest.MemoryTestOutputBoundary;
import use_case.TestSelection.TestSelectionInputBoundary;
import use_case.TestSelection.TestSelectionInteractor;
import use_case.TestSelection.TestSelectionOutputBoundary;
import interface_adapter.TestSelection.TestSelectionController;
import interface_adapter.TestSelection.TestSelectionPresenter;
import view.*;
import interface_adapter.TestSelection.TestSelectionViewModel;

import javax.swing.*;
import java.awt.*;

public class TestAppBuilder {

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    private TestSelectionView testSelectionView;
    private TestSelectionViewModel testSelectionViewModel;
    private MemoryTestViewModel memoryTestViewModel;
    private AttentionTestViewModel attentionTestViewModel;
    private MemorizationView memorizationView;
    private AttentionTestView attentionTestView;
    private AnsweringView answeringView;
    private MemoryTestResultsView memoryTestResultsView;
    private AttentionTestResultsView attentionTestResultsView;

    final RegularUser regularUser = new RegularUser("TestUser");
    final SupabaseUserDataAccessObject userDataAccessObject = new SupabaseUserDataAccessObject();
    final MemoryTestDataAccessInterface memoryTestDataAccessObject = new MemoryTestDataAccessInterface();
    public TestAppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public TestAppBuilder addTestSelectionView()
    {
        testSelectionViewModel = new TestSelectionViewModel();
        testSelectionView = new TestSelectionView(testSelectionViewModel);
        cardPanel.add(testSelectionView, testSelectionViewModel.VIEW_NAME);
        return this;
    }

    public TestAppBuilder addMemoryTestView() {
        memoryTestViewModel = new MemoryTestViewModel();

        memorizationView = new MemorizationView(memoryTestViewModel);
        answeringView = new AnsweringView(memoryTestViewModel);
        memoryTestResultsView = new MemoryTestResultsView(memoryTestViewModel);

        cardPanel.add(memorizationView, MemoryTestGameState.MEMORIZATION.name());
        cardPanel.add(answeringView, MemoryTestGameState.ANSWER.name());
        cardPanel.add(memoryTestResultsView, MemoryTestGameState.MEMORY_TEST_RESULTS.name());
        return this;
    }

    public TestAppBuilder addAttentionTestView() {
        attentionTestViewModel = new AttentionTestViewModel();

        attentionTestView = new AttentionTestView(attentionTestViewModel);
        attentionTestResultsView = new AttentionTestResultsView(attentionTestViewModel);

        cardPanel.add(attentionTestView, AttentionTestGameState.PLAY.name());
        cardPanel.add(attentionTestResultsView, AttentionTestGameState.ATTENTION_TEST_RESULTS.name());
        return this;
    }

    public TestAppBuilder addTestSelectionUseCase()
    {
        final TestSelectionOutputBoundary testSelectionOutputBoundary = new TestSelectionPresenter(viewManagerModel,
                testSelectionViewModel, memoryTestViewModel, attentionTestViewModel);


        final TestSelectionInputBoundary testSelectionInteractor = new TestSelectionInteractor(
                userDataAccessObject, testSelectionOutputBoundary);

        TestSelectionController controller = new TestSelectionController(testSelectionInteractor);
        testSelectionView.setTestSelectionController(controller);
        return this;
    }

    public TestAppBuilder addMemoryTestUseCase() {
        MemoryTestOutputBoundary memoryTestOutputBoundary =
                new MemoryTestPresenter(memoryTestViewModel, viewManagerModel);

        MemoryTestInputBoundary memoryTestInteractor =
                new MemoryTestInteractor(
                        memoryTestOutputBoundary,
                        memoryTestDataAccessObject, userDataAccessObject

                );

        MemoryTestController memoryTestController = new MemoryTestController(memoryTestInteractor);

        memorizationView.setMemoryTestController(memoryTestController);
        answeringView.setMemoryTestController(memoryTestController);
        return this;
    }

    public TestAppBuilder addAttentionTestUseCase() {
        AttentionTestOutputBoundary attentionTestOutputBoundary =
                new AttentionTestPresenter(attentionTestViewModel, viewManagerModel);

        AttentionTestInputBoundary attentionTestInteractor =
                new AttentionTestInteractor(
                        attentionTestOutputBoundary, userDataAccessObject);

        AttentionTestController attentionTestController = new AttentionTestController(attentionTestInteractor);

        attentionTestView.setAttentionTestController(attentionTestController);
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("User Test Selection Example");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(TestSelectionViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);

        return application;
    }

}
