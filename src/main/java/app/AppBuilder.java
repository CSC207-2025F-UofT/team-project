package app;

import data_access.CommunitySaveDataAccess;
import data_access.ImageDataAccessObject;
import data_access.InMemoryUserSession;
import data_access.SavedProjectsDataAccess;
import entity.Project;
import entity.User;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.BrowseCommunityPresenter;
import interface_adapter.browse_community.CommunityViewModel;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawPresenter;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.import_image.ImportImageController;
import interface_adapter.import_image.ImportImagePresenter;
import interface_adapter.publish_project.PublishProjectController;
import interface_adapter.publish_project.PublishProjectPresenter;
import use_case.authentication.UserSession;
import use_case.browse_community.BrowseCommunityInputBoundary;
import use_case.browse_community.BrowseCommunityInteractor;
import use_case.browse_community.BrowseCommunityOutputBoundary;
import use_case.free_draw.FreeDrawInputBoundary;
import use_case.free_draw.FreeDrawInteractor;
import use_case.free_draw.FreeDrawOutputBoundary;
import use_case.import_image.ImportImageInputBoundary;
import use_case.import_image.ImportImageInteractor;
import use_case.import_image.ImportImageOutputBoundary;
import use_case.publish_project.PublishProjectInputBoundary;
import use_case.publish_project.PublishProjectInteractor;
import use_case.publish_project.PublishProjectOutputBoundary;
import view.CanvasView;
import view.CommunityView;
import view.HomeView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Paths;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // DAOs
    private final SavedProjectsDataAccess savedProjectsDataAccess = new SavedProjectsDataAccess();
    private final CommunitySaveDataAccess communityDataAccess = new CommunitySaveDataAccess();
    private final ImageDataAccessObject imageDataAccess =
            new ImageDataAccessObject(Paths.get("local_data", "projects"));
    private final UserSession userSession = new InMemoryUserSession();

    // ViewModels
    private HomeViewModel homeViewModel;
    private CanvasViewModel canvasViewModel;
    private FreeDrawViewModel freeDrawViewModel;
    private CommunityViewModel communityViewModel;

    // Views
    private HomeView homeView;
    private CanvasView canvasView;
    private CommunityView communityView;

    // Temp until open project is ready
    private final User demoUser = new User("1351", "Alex", "email", "1234");
    private final Project demoProject = new Project("My Drawing");

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        demoUser.addProject(demoProject);
        userSession.setCurrentUser(demoUser);
        savedProjectsDataAccess.setCurrentProject(demoProject);
    }

    public AppBuilder addHomeView() {
        homeViewModel = new HomeViewModel();
        homeViewModel.getState().setUser(userSession.getCurrentUser());
        homeView = new HomeView(homeViewModel);
        homeView.setViewManagerModel(viewManagerModel);
        cardPanel.add(homeView, HomeViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addCanvasView() {
        canvasViewModel = new CanvasViewModel();
        CanvasState canvasState = canvasViewModel.getState();
        canvasState.setProjectId(demoProject.getId());
        canvasState.setTitle(demoProject.getName());
        canvasState.setCanvasWidth(800);
        canvasState.setCanvasHeight(600);
        canvasState.setCanvasColour(Color.WHITE);
        canvasState.setCanvas(demoProject.getCanvas());

        freeDrawViewModel = new FreeDrawViewModel();
        canvasView = new CanvasView(canvasViewModel, freeDrawViewModel);
        canvasView.setViewManagerModel(viewManagerModel);
        cardPanel.add(canvasView, CanvasViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addCommunityView() {
        communityViewModel = new CommunityViewModel();
        communityViewModel.getState().setUser(userSession.getCurrentUser());
        communityView = new CommunityView(communityViewModel);
        communityView.setViewManagerModel(viewManagerModel);
        cardPanel.add(communityView, CommunityViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addFreeDrawUseCase() {
        FreeDrawOutputBoundary presenter = new FreeDrawPresenter(freeDrawViewModel);
        FreeDrawInputBoundary interactor = new FreeDrawInteractor(savedProjectsDataAccess, presenter);
        FreeDrawController controller = new FreeDrawController(interactor);
        canvasView.setFreeDrawController(controller);
        return this;
    }

    public AppBuilder addImportImageUseCase() {
        ImportImageOutputBoundary presenter = new ImportImagePresenter(canvasViewModel);
        ImportImageInputBoundary interactor = new ImportImageInteractor(
                imageDataAccess, savedProjectsDataAccess, presenter
        );
        ImportImageController controller = new ImportImageController(interactor);
        canvasView.setImportImageController(controller);
        return this;
    }

    public AppBuilder addPublishProjectUseCase() {
        PublishProjectOutputBoundary presenter = new PublishProjectPresenter(canvasViewModel);
        PublishProjectInputBoundary interactor = new PublishProjectInteractor(
                savedProjectsDataAccess, communityDataAccess, presenter, userSession
        );
        PublishProjectController controller = new PublishProjectController(interactor);
        canvasView.setPublishProjectController(controller);
        return this;
    }

    public AppBuilder addBrowseCommunityUseCase() {
        BrowseCommunityOutputBoundary presenter = new BrowseCommunityPresenter(communityViewModel);
        BrowseCommunityInputBoundary interactor = new BrowseCommunityInteractor(communityDataAccess, presenter, userSession);
        BrowseCommunityController controller = new BrowseCommunityController(interactor);
        communityView.setBrowseCommunityController(controller);
        homeView.setBrowseCommunityController(controller);
        controller.loadCommunity();
        return this;
    }

    public JFrame build() {
        JFrame application = new JFrame("Collage Studio");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setSize(1200, 800);
        application.setLocationRelativeTo(null);
        application.add(cardPanel);

        viewManagerModel.setState(HomeViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}